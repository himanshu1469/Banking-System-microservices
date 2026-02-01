package com.personal.bankingsystem.transactionservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Payload for banking intents. Fields validated by backend based on intent.
 */
@Data
@Schema(description = "Intent-specific payload")
public class BankingIntentPayload {

    @Schema(description = "Account number for balance inquiry or debit side")
    private String accountNumber;

    @Schema(description = "Source account for TRANSFER or WITHDRAWAL")
    private String fromAccountNumber;

    @Schema(description = "Destination account for TRANSFER or DEPOSIT")
    private String toAccountNumber;

    @Schema(description = "Amount for TRANSFER, DEPOSIT, WITHDRAWAL")
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    private BigDecimal amount;

    @Schema(description = "Customer ID for transaction linkage (required for TRANSFER, DEPOSIT, WITHDRAWAL)")
    private Long customerId;

    @Schema(description = "Optional description or reference")
    private String description;
}
