package com.personal.bankingsystem.transactionservice.controller;

import com.personal.bankingsystem.transactionservice.dto.BankingIntentRequest;
import com.personal.bankingsystem.transactionservice.dto.BankingIntentResponse;
import com.personal.bankingsystem.transactionservice.dto.BankingIntentPayload;
import com.personal.bankingsystem.transactionservice.model.Transaction;
import com.personal.bankingsystem.transactionservice.model.TransactionType;
import com.personal.bankingsystem.transactionservice.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Structured API for LLM conversational banking.
 * LLM performs intent extraction only; all business rules, validation, and execution are enforced here.
 */
@RestController
@RequestMapping("/api/v1/intents")
@Tag(name = "Banking Intents", description = "Schema-validated banking actions for LLM integration")
public class BankingIntentController {

    private static final Logger log = LoggerFactory.getLogger(BankingIntentController.class);

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private WebClient accountServiceWebClient;

    @PostMapping("/execute")
    @Operation(summary = "Execute banking intent", description = "Converts natural language–derived intent into deterministic banking action with server-side validation")
    public ResponseEntity<BankingIntentResponse> executeIntent(@Valid @RequestBody BankingIntentRequest request) {
        String intent = request.getIntent().toUpperCase().trim();
        BankingIntentPayload payload = request.getPayload();
        String idempotencyKey = request.getIdempotencyKey();

        log.info("Executing intent: {} with idempotencyKey: {}", intent, idempotencyKey);

        switch (intent) {
            case "BALANCE_INQUIRY":
                return ResponseEntity.ok(handleBalanceInquiry(payload));
            case "TRANSFER":
                return ResponseEntity.ok(handleTransfer(payload, idempotencyKey));
            case "DEPOSIT":
                return ResponseEntity.ok(handleDeposit(payload, idempotencyKey));
            case "WITHDRAWAL":
                return ResponseEntity.ok(handleWithdrawal(payload, idempotencyKey));
            default:
                return ResponseEntity.badRequest()
                        .body(BankingIntentResponse.builder()
                                .intent(intent)
                                .success(false)
                                .message("Unsupported intent: " + intent + ". Use BALANCE_INQUIRY, TRANSFER, DEPOSIT, WITHDRAWAL.")
                                .build());
        }
    }

    private BankingIntentResponse handleBalanceInquiry(BankingIntentPayload payload) {
        String accountNumber = payload.getAccountNumber() != null ? payload.getAccountNumber() : payload.getFromAccountNumber();
        if (accountNumber == null || accountNumber.isBlank()) {
            return BankingIntentResponse.builder()
                    .intent("BALANCE_INQUIRY")
                    .success(false)
                    .message("accountNumber or fromAccountNumber is required for BALANCE_INQUIRY")
                    .build();
        }
        try {
            Map<?, ?> account = accountServiceWebClient.get()
                    .uri("/accounts/by-number/{accountNumber}", accountNumber)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            if (account != null && account.containsKey("balance")) {
                Object balance = account.get("balance");
                return BankingIntentResponse.builder()
                        .intent("BALANCE_INQUIRY")
                        .success(true)
                        .message("Balance retrieved")
                        .accountNumber(accountNumber)
                        .balance(balance != null ? new BigDecimal(balance.toString()) : null)
                        .build();
            }
        } catch (WebClientResponseException.NotFound e) {
            return BankingIntentResponse.builder()
                    .intent("BALANCE_INQUIRY")
                    .success(false)
                    .message("Account not found: " + accountNumber)
                    .build();
        } catch (Exception e) {
            log.error("Balance inquiry failed for account {}: {}", accountNumber, e.getMessage());
            return BankingIntentResponse.builder()
                    .intent("BALANCE_INQUIRY")
                    .success(false)
                    .message("Service error: " + e.getMessage())
                    .build();
        }
        return BankingIntentResponse.builder()
                .intent("BALANCE_INQUIRY")
                .success(false)
                .message("Unable to retrieve balance")
                .build();
    }

    private BankingIntentResponse handleTransfer(BankingIntentPayload payload, String idempotencyKey) {
        if (payload.getFromAccountNumber() == null || payload.getToAccountNumber() == null || payload.getAmount() == null || payload.getCustomerId() == null) {
            return BankingIntentResponse.builder()
                    .intent("TRANSFER")
                    .success(false)
                    .message("TRANSFER requires fromAccountNumber, toAccountNumber, amount, and customerId")
                    .build();
        }
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return BankingIntentResponse.builder()
                    .intent("TRANSFER")
                    .success(false)
                    .message("idempotencyKey is required for TRANSFER to prevent duplicate execution")
                    .build();
        }
        Transaction tx = Transaction.builder()
                .idempotencyKey(idempotencyKey)
                .fromAccountNumber(payload.getFromAccountNumber())
                .toAccountNumber(payload.getToAccountNumber())
                .customerId(payload.getCustomerId())
                .transactionType(TransactionType.TRANSFER)
                .amount(payload.getAmount())
                .description(payload.getDescription())
                .build();
        Transaction saved = transactionService.createTransaction(tx);
        return BankingIntentResponse.builder()
                .intent("TRANSFER")
                .success(true)
                .message("Transfer submitted for processing")
                .transactionId(saved.getTransactionId())
                .transactionStatus(saved.getStatus().name())
                .build();
    }

    private BankingIntentResponse handleDeposit(BankingIntentPayload payload, String idempotencyKey) {
        if (payload.getToAccountNumber() == null || payload.getAmount() == null || payload.getCustomerId() == null) {
            return BankingIntentResponse.builder()
                    .intent("DEPOSIT")
                    .success(false)
                    .message("DEPOSIT requires toAccountNumber, amount, and customerId")
                    .build();
        }
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return BankingIntentResponse.builder()
                    .intent("DEPOSIT")
                    .success(false)
                    .message("idempotencyKey is required for DEPOSIT")
                    .build();
        }
        Transaction tx = Transaction.builder()
                .idempotencyKey(idempotencyKey)
                .toAccountNumber(payload.getToAccountNumber())
                .customerId(payload.getCustomerId())
                .transactionType(TransactionType.DEPOSIT)
                .amount(payload.getAmount())
                .description(payload.getDescription())
                .build();
        Transaction saved = transactionService.createTransaction(tx);
        return BankingIntentResponse.builder()
                .intent("DEPOSIT")
                .success(true)
                .message("Deposit submitted for processing")
                .transactionId(saved.getTransactionId())
                .transactionStatus(saved.getStatus().name())
                .build();
    }

    private BankingIntentResponse handleWithdrawal(BankingIntentPayload payload, String idempotencyKey) {
        if (payload.getFromAccountNumber() == null || payload.getAmount() == null || payload.getCustomerId() == null) {
            return BankingIntentResponse.builder()
                    .intent("WITHDRAWAL")
                    .success(false)
                    .message("WITHDRAWAL requires fromAccountNumber, amount, and customerId")
                    .build();
        }
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return BankingIntentResponse.builder()
                    .intent("WITHDRAWAL")
                    .success(false)
                    .message("idempotencyKey is required for WITHDRAWAL")
                    .build();
        }
        Transaction tx = Transaction.builder()
                .idempotencyKey(idempotencyKey)
                .fromAccountNumber(payload.getFromAccountNumber())
                .customerId(payload.getCustomerId())
                .transactionType(TransactionType.WITHDRAWAL)
                .amount(payload.getAmount())
                .description(payload.getDescription())
                .build();
        Transaction saved = transactionService.createTransaction(tx);
        return BankingIntentResponse.builder()
                .intent("WITHDRAWAL")
                .success(true)
                .message("Withdrawal submitted for processing")
                .transactionId(saved.getTransactionId())
                .transactionStatus(saved.getStatus().name())
                .build();
    }
}
