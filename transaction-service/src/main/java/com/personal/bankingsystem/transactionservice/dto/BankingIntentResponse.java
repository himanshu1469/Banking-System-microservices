package com.personal.bankingsystem.transactionservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Unified response for banking intents (LLM-friendly, schema-validated).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Result of executing a banking intent")
public class BankingIntentResponse {

    @Schema(description = "Intent that was executed")
    private String intent;

    @Schema(description = "Success or failure")
    private boolean success;

    @Schema(description = "Human-readable message")
    private String message;

    @Schema(description = "Balance for BALANCE_INQUIRY")
    private BigDecimal balance;

    @Schema(description = "Account number for balance response")
    private String accountNumber;

    @Schema(description = "Transaction ID for TRANSFER/DEPOSIT/WITHDRAWAL")
    private String transactionId;

    @Schema(description = "Transaction status when applicable")
    private String transactionStatus;
}
