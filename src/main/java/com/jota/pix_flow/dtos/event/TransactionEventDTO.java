package com.jota.pix_flow.dtos.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class TransactionEventDTO {
    private UUID transactionId;

    private Long fromAccountId;

    private Long toAccountId;

    private BigDecimal amount;
}
