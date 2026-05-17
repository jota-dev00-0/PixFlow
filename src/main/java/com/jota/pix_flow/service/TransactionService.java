package com.jota.pix_flow.service;

import com.jota.pix_flow.dtos.request.TransactionRequestDTO;
import com.jota.pix_flow.dtos.response.TransactionResponseDTO;
import com.jota.pix_flow.entity.Account;
import com.jota.pix_flow.entity.Transaction;
import com.jota.pix_flow.entity.enums.TransactionStatus;
import com.jota.pix_flow.exception.AccountNotFound;
import com.jota.pix_flow.mapper.TransactionMapper;
import com.jota.pix_flow.repository.AccountRepository;
import com.jota.pix_flow.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository repository;

    @Autowired
    private TransactionMapper mapper;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Transactional
    public TransactionResponseDTO createTransfer(TransactionRequestDTO dto){
        Account accountFrom = accountRepository.findById(dto.getFromAccountId())
                .orElseThrow(() -> new AccountNotFound());
        Account accountTo = accountRepository.findById(dto.getToAccountId())
                .orElseThrow(() -> new AccountNotFound());

        BigDecimal amount = dto.getAmount();
        Transaction transaction = new Transaction();

        transaction.setTransactionId(UUID.randomUUID());
        transaction.setFromAccountId(dto.getFromAccountId());
        transaction.setToAccountId(dto.getToAccountId());
        transaction.setAmount(dto.getAmount());

        if (isTransactionAllowed(accountFrom, amount)){
            transaction.setStatus(TransactionStatus.SUCCESS);
            accountService.debit(accountFrom, dto.getAmount());
            accountService.credit(accountTo, dto.getAmount());

        }else {
            transaction.setStatus(TransactionStatus.FAILED);
        }

        repository.save(transaction);

        return mapper.toDto(transaction);
    }

    public List<TransactionResponseDTO> listTransactions(){
        return mapper.toListDto(repository.findAll());
    }


    private boolean isTransactionAllowed(Account fromAccount, BigDecimal valueToTransfer){
        if ((fromAccount.getBalance().subtract(valueToTransfer).compareTo(BigDecimal.ZERO) >= 0)){
            return true;
        }else {
            return false;
        }
    };

    private void updateBalance(Account fromAccount, Account toAccount, BigDecimal valueToTransfer){
        BigDecimal balanceFromAccount = fromAccount.getBalance();
        balanceFromAccount.subtract(valueToTransfer);

        BigDecimal balanceToAccount = fromAccount.getBalance();
        balanceToAccount.add(valueToTransfer);
    }
}
