package com.jota.pix_flow.service;

import com.jota.pix_flow.dtos.event.TransactionCreatedEvent;
import com.jota.pix_flow.dtos.event.TransactionEventDTO;
import com.jota.pix_flow.dtos.request.TransactionRequestDTO;
import com.jota.pix_flow.dtos.response.TransactionResponseDTO;
import com.jota.pix_flow.entity.Account;
import com.jota.pix_flow.entity.Transaction;
import com.jota.pix_flow.entity.enums.TransactionStatus;
import com.jota.pix_flow.exception.AccountNotFound;
import com.jota.pix_flow.kafka.producer.TransactionProducer;
import com.jota.pix_flow.mapper.TransactionMapper;
import com.jota.pix_flow.repository.AccountRepository;
import com.jota.pix_flow.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository repository;

    @Autowired
    private TransactionMapper mapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Transactional
    public TransactionResponseDTO createTransfer(TransactionRequestDTO dto, UUID transactionId){

        Transaction existing = repository.findByTransactionId(transactionId);

        if (existing != null){
            return mapper.toDto(existing);
        }


        Transaction transaction = new Transaction();

        transaction.setTransactionId(transactionId);
        transaction.setFromAccountId(dto.getFromAccountId());
        transaction.setToAccountId(dto.getToAccountId());
        transaction.setAmount(dto.getAmount());
        transaction.setStatus(TransactionStatus.PENDING);

        repository.save(transaction);

        TransactionEventDTO eventDTO = new TransactionEventDTO(transaction.getTransactionId(),
                transaction.getFromAccountId(),
                transaction.getToAccountId(),
                transaction.getAmount());

        eventPublisher.publishEvent(new TransactionCreatedEvent(eventDTO));

        return mapper.toDto(transaction);
    }

    public TransactionResponseDTO returnTransaction(UUID transactionId){
        Transaction transaction = repository.findByTransactionId(transactionId);
        return mapper.toDto(transaction);
    }

    public List<TransactionResponseDTO> listTransactions(){
        return mapper.toListDto(repository.findAll());
    }
}
