package com.jota.pix_flow.dtos.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class TransactionRequestDTO {

    @NotNull(message = "fromAccountId é obrigatório")
    private Long fromAccountId;

    @NotNull(message = "toAccountId é obrigatório")
    private Long toAccountId;

    @NotNull(message = "amount é obrigatório")
    @Positive(message = "amount deve ser maior que zero")
    private BigDecimal amount;
}
