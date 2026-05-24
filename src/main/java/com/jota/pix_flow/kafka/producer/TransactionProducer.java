package com.jota.pix_flow.kafka.producer;

import com.jota.pix_flow.dtos.event.TransactionEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class TransactionProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapAdress;

    public void send(TransactionEventDTO dto){
        log.info("transaction sended: {} - {} - {}", dto.getToAccountId(), dto.getTransactionId(), dto.getToAccountId());
        kafkaTemplate.send("transaction-process", dto);
    }

}
