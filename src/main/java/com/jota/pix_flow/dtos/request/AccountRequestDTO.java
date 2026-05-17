package com.jota.pix_flow.dtos.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AccountRequestDTO {
    String ownerName;
    BigDecimal balance;
}
