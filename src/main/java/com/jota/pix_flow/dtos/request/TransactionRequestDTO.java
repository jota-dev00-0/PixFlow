package com.jota.pix_flow.dtos.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class TransactionRequestDTO {
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
}
