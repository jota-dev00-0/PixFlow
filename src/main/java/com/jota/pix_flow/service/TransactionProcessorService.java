package com.jota.pix_flow.service;

import com.jota.pix_flow.dtos.event.TransactionEventDTO;
import com.jota.pix_flow.entity.Account;
import com.jota.pix_flow.entity.Transaction;
import com.jota.pix_flow.entity.enums.TransactionStatus;
import com.jota.pix_flow.exception.AccountNotFound;
import com.jota.pix_flow.mapper.TransactionMapper;
import com.jota.pix_flow.repository.AccountRepository;
import com.jota.pix_flow.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionProcessorService {

    private final TransactionRepository repository;
    private final AccountService accountService;
    private final AccountRepository accountRepository;

    @Transactional
    public void process(TransactionEventDTO dto){
        Account accountFrom = accountRepository.findById(dto.getFromAccountId())
                .orElseThrow(() -> new AccountNotFound());
        Account accountTo = accountRepository.findById(dto.getToAccountId())
                .orElseThrow(() -> new AccountNotFound());

        Transaction transaction = repository.findByTransactionId(dto.getTransactionId());

        if (isTransactionAllowed(accountFrom, dto.getAmount())){
            transaction.setStatus(TransactionStatus.SUCCESS);

            accountService.debit(accountFrom, dto.getAmount());
            accountService.credit(accountTo, dto.getAmount());

            accountRepository.save(accountFrom);
            accountRepository.save(accountTo);
        }else {
            transaction.setStatus(TransactionStatus.FAILED);
        }

        repository.save(transaction);
    }


    private boolean isTransactionAllowed(Account fromAccount, BigDecimal valueToTransfer){
        if ((fromAccount.getBalance().subtract(valueToTransfer).compareTo(BigDecimal.ZERO) >= 0)){
            return true;
        }else {
            return false;
        }
    };
}
