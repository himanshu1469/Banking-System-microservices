package com.personal.bankingsystem.transactionservice.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDTO {
    private Long id;
    private String transactionId;
    private String idempotencyKey;
    private String fromAccountNumber;
    private String toAccountNumber;
    private Long customerId;
    private String transactionType;
    private BigDecimal amount;
    private String description;
    private String reference;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
} 