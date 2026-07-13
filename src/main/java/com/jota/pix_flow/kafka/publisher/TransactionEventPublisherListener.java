package com.jota.pix_flow.kafka.publisher;

import com.jota.pix_flow.dtos.event.TransactionCreatedEvent;
import com.jota.pix_flow.kafka.producer.TransactionProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TransactionEventPublisherListener {

    private final TransactionProducer producer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransactionCreated(TransactionCreatedEvent event){
        producer.send(event.dto());
    }
}
