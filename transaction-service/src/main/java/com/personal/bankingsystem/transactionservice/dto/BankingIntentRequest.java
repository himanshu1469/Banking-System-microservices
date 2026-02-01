package com.personal.bankingsystem.transactionservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Schema-validated request for LLM conversational banking.
 * LLM extracts intent and payload; backend enforces all business rules and execution.
 */
@Data
@Schema(description = "Structured banking intent from conversational/LLM layer")
public class BankingIntentRequest {

    @NotBlank(message = "Intent is required")
    @Schema(description = "Deterministic intent: BALANCE_INQUIRY, TRANSFER, DEPOSIT, WITHDRAWAL", example = "TRANSFER")
    private String intent;

    @Schema(description = "Idempotency key for transaction intents to prevent duplicate execution", example = "conv-abc-123")
    private String idempotencyKey;

    @NotNull(message = "Payload is required")
    @Valid
    @Schema(description = "Intent-specific payload validated by backend")
    private BankingIntentPayload payload;
}
