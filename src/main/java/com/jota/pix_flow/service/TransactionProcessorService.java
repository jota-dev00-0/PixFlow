package com.jota.pix_flow.service;

import com.jota.pix_flow.dtos.event.TransactionEventDTO;
import com.jota.pix_flow.entity.Account;
import com.jota.pix_flow.entity.Transaction;
import com.jota.pix_flow.entity.enums.TransactionStatus;
import com.jota.pix_flow.exception.AccountNotFound;
import com.jota.pix_flow.redis.exception.LockNotAcquiredException;
import com.jota.pix_flow.redis.idempotency.IdempotencyService;
import com.jota.pix_flow.redis.lock.DistributedLockService;
import com.jota.pix_flow.repository.AccountRepository;
import com.jota.pix_flow.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionProcessorService {

    private final TransactionRepository repository;
    private final AccountService accountService;
    private final AccountRepository accountRepository;
    private final DistributedLockService lockService;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper mapper;

    @Transactional
    public void process(TransactionEventDTO dto) throws Exception {

        // wasProcessed — retorna early se já concluído
        if (idempotencyService.wasProcessed(dto.getTransactionId())) {
            log.info("Transaction already processed: {}", dto.getTransactionId());
            return;
        }

        // markProcessing — evita processamento paralelo
        if (!idempotencyService.markProcessing(dto.getTransactionId())) {
            throw new RuntimeException("Request in progress, please wait.");
        }

        // acquireLock
        if (!lockService.acquireLock(dto.getFromAccountId(), dto.getToAccountId())) {
            idempotencyService.removeProcessing(dto.getTransactionId());
            throw new LockNotAcquiredException();
        }

        try {
            // processar transferência
            Account accountFrom = accountRepository.findById(dto.getFromAccountId())
                    .orElseThrow(AccountNotFound::new);

            Account accountTo = accountRepository.findById(dto.getToAccountId())
                    .orElseThrow(AccountNotFound::new);

            Transaction transaction = repository.findByTransactionId(dto.getTransactionId());

            if (isTransactionAllowed(accountFrom, dto.getAmount())) {
                transaction.setStatus(TransactionStatus.SUCCESS);
                accountService.debit(accountFrom, dto.getAmount());
                accountService.credit(accountTo, dto.getAmount());
                accountRepository.save(accountFrom);
                accountRepository.save(accountTo);
            } else {
                transaction.setStatus(TransactionStatus.FAILED);
            }

            repository.save(transaction);

            Map<String, String> result = Map.of(
                    "transactionId", dto.getTransactionId().toString(),
                    "status", transaction.getStatus().name()
            );
            String value = mapper.writeValueAsString(result);
            idempotencyService.saveResult(dto.getTransactionId(), value);

            idempotencyService.removeProcessing(dto.getTransactionId());

        } catch (Exception e) {
            log.error("Error processing transaction {}", dto.getTransactionId(), e);
            idempotencyService.removeProcessing(dto.getTransactionId());
            throw e;

        } finally {

            lockService.releaseLock(dto.getFromAccountId(), dto.getToAccountId());
        }
    }


    private boolean isTransactionAllowed(Account fromAccount, BigDecimal valueToTransfer){
        if ((fromAccount.getBalance().subtract(valueToTransfer).compareTo(BigDecimal.ZERO) >= 0)){
            return true;
        }else {
            return false;
        }
    };
}
