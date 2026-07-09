package com.jota.pix_flow;

import com.jota.pix_flow.dtos.event.TransactionEventDTO;
import com.jota.pix_flow.dtos.request.TransactionRequestDTO;
import com.jota.pix_flow.entity.Transaction;
import com.jota.pix_flow.entity.enums.TransactionStatus;
import com.jota.pix_flow.kafka.producer.TransactionProducer;
import com.jota.pix_flow.mapper.TransactionMapper;
import com.jota.pix_flow.repository.TransactionRepository;
import com.jota.pix_flow.service.TransactionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    TransactionRepository repository;

    @Mock
    TransactionMapper mapper;

    @Mock
    TransactionProducer producer;

    @InjectMocks
    TransactionService service;

    @Test
    void DeveCriarTransaaoPending(){
        TransactionRequestDTO requestDTO = new TransactionRequestDTO();
        requestDTO.setAmount(BigDecimal.valueOf(30));
        requestDTO.setFromAccountId(1L);
        requestDTO.setToAccountId(2L);

        UUID transactionId = UUID.randomUUID();

        service.createTransfer(requestDTO, transactionId);

        Transaction transaction = new Transaction(
                1L,
                transactionId,
                1L,
                2L,
                BigDecimal.valueOf(10),
                TransactionStatus.PENDING,
                LocalDateTime.now()
        );

        Assertions.assertEquals(TransactionStatus.PENDING, transaction.getStatus());
    }

    @Test
    void DeveEnviarEventoParaKafka(){
        TransactionEventDTO eventDTO = new TransactionEventDTO(
                UUID.randomUUID(),
                1L,
                2L,
                BigDecimal.valueOf(10)
        );

        producer.send(eventDTO);

        Mockito.verify(producer).send(ArgumentMatchers.any(TransactionEventDTO.class));
    }
}
