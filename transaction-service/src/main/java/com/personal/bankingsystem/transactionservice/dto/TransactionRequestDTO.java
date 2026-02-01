package com.personal.bankingsystem.transactionservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionRequestDTO {
    /** Idempotency key to prevent duplicate transaction creation. Required for TRANSFER/DEPOSIT/WITHDRAWAL. */
    private String idempotencyKey;
    private String fromAccountNumber;
    private String toAccountNumber;
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    @NotNull(message = "Transaction type is required")
    private String transactionType;
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    private BigDecimal amount;
    private String description;
    private String reference;
} 