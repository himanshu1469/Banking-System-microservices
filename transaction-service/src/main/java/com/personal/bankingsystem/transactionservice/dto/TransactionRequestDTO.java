package com.personal.bankingsystem.transactionservice.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionRequestDTO {
    private String fromAccountNumber;
    private String toAccountNumber;
    private Long customerId;
    private String transactionType;
    private BigDecimal amount;
    private String description;
    private String reference;
} 