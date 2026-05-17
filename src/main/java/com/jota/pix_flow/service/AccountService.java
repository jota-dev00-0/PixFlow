package com.jota.pix_flow.service;

import com.jota.pix_flow.dtos.request.AccountRequestDTO;
import com.jota.pix_flow.dtos.response.AccountResponseDTO;
import com.jota.pix_flow.entity.Account;
import com.jota.pix_flow.exception.AccountNotFound;
import com.jota.pix_flow.mapper.AccountMapper;
import com.jota.pix_flow.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    @Autowired
    private AccountRepository repository;

    @Autowired
    private AccountMapper mapper;

    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO dto){
        Account account = Account.builder()
                .ownerName(dto.getOwnerName())
                .balance(dto.getBalance())
                .createdAt(LocalDateTime.now())
                .build();
        repository.save(account);
        return mapper.toDto(account);
    }

    public AccountResponseDTO returnAccount(Long id){
        return mapper.toDto(repository.findById(id)
                .orElseThrow(() -> new AccountNotFound("Acount Not Found With id: " + id)));
    }

    public List<AccountResponseDTO> listAccount(){
        return mapper.toListDto(repository.findAll());
    }

    protected void debit(Account account, BigDecimal value) {
        BigDecimal currentBalance = account.getBalance();
        BigDecimal newBalance = currentBalance.subtract(value);
        account.setBalance(newBalance);
    }

    protected void credit(Account account, BigDecimal value){
        BigDecimal currentBalance = account.getBalance();
        BigDecimal newBalance = currentBalance.add(value);
        account.setBalance(newBalance);
    }

}
