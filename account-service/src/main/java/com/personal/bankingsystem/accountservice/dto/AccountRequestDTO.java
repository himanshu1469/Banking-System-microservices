package com.personal.bankingsystem.accountservice.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountRequestDTO {
    private Long customerId;
    private String accountType;
    private BigDecimal initialBalance;
} 