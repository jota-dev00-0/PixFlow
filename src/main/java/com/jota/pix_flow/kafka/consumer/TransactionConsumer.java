package com.jota.pix_flow.kafka.consumer;

import com.jota.pix_flow.dtos.event.TransactionEventDTO;
import com.jota.pix_flow.entity.Transaction;
import com.jota.pix_flow.service.TransactionProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionConsumer {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapAdress;

    @Autowired
    private TransactionProcessorService processorService;

    @Bean
    public ConsumerFactory<String, TransactionEventDTO> consumerFactory(){
        Map<String,Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAdress);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "transaction-consumer");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JacksonJsonDeserializer.class);
        props.put(JacksonJsonDeserializer.TRUSTED_PACKAGES, "com.jota.pix_flow.dtos.event");
        props.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE,
                "com.jota.pix_flow.dtos.event.TransactionEventDTO");

        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        return new  DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TransactionEventDTO> kafkaListenerContainerFactory(){
        ConcurrentKafkaListenerContainerFactory<String, TransactionEventDTO> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory());
        return factory;
    }

    @KafkaListener(topics = "transaction-process", groupId = "transaction-consumer")
    public void consume(TransactionEventDTO dto) throws Exception {
        log.info("transaction recieved: {} - {} - {}", dto.getToAccountId(), dto.getTransactionId(), dto.getToAccountId());
        processorService.process(dto);
    }

}
