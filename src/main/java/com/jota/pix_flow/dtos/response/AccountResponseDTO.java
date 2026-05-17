package com.jota.pix_flow.dtos.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class AccountResponseDTO {
    Long id;
    String ownerName;
    LocalDateTime createdAt;
    BigDecimal balance;
}
