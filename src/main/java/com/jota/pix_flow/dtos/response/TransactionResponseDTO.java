package com.jota.pix_flow.dtos.response;

import com.jota.pix_flow.entity.enums.TransactionStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@Setter
public class TransactionResponseDTO {

    private UUID transactionId;

    private Long fromAccountId;

    private Long toAccountId;

    private BigDecimal amount;

    private TransactionStatus status;

    private LocalDateTime createdAt;
}