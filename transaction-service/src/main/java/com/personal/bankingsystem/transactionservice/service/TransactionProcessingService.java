package com.personal.bankingsystem.transactionservice.service;

import com.personal.bankingsystem.transactionservice.model.Transaction;
import com.personal.bankingsystem.transactionservice.model.TransactionStatus;
import com.personal.bankingsystem.transactionservice.model.TransactionType;
import com.personal.bankingsystem.transactionservice.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Processes a transaction by calling account-service debit/credit and updating status.
 * Idempotent: uses transactionId-based idempotency keys for account operations.
 */
@Service
public class TransactionProcessingService {

    private static final Logger log = LoggerFactory.getLogger(TransactionProcessingService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private WebClient accountServiceWebClient;

    @Transactional
    public void processTransaction(Transaction tx) {
        try {
            switch (tx.getTransactionType()) {
                case TRANSFER:
                    if (tx.getFromAccountNumber() == null || tx.getToAccountNumber() == null) {
                        failTransaction(tx, "TRANSFER requires fromAccountNumber and toAccountNumber");
                        return;
                    }
                    debitAccount(tx.getFromAccountNumber(), tx.getTransactionId() + "-debit", tx.getAmount(), tx.getDescription());
                    creditAccount(tx.getToAccountNumber(), tx.getTransactionId() + "-credit", tx.getAmount(), tx.getDescription());
                    break;
                case DEPOSIT:
                    if (tx.getToAccountNumber() == null) {
                        failTransaction(tx, "DEPOSIT requires toAccountNumber");
                        return;
                    }
                    creditAccount(tx.getToAccountNumber(), tx.getTransactionId() + "-credit", tx.getAmount(), tx.getDescription());
                    break;
                case WITHDRAWAL:
                    if (tx.getFromAccountNumber() == null) {
                        failTransaction(tx, "WITHDRAWAL requires fromAccountNumber");
                        return;
                    }
                    debitAccount(tx.getFromAccountNumber(), tx.getTransactionId() + "-debit", tx.getAmount(), tx.getDescription());
                    break;
                default:
                    log.info("Transaction type {} not applied to balances, marking completed", tx.getTransactionType());
            }
            tx.setStatus(TransactionStatus.COMPLETED);
            tx.setProcessedAt(LocalDateTime.now());
            transactionRepository.save(tx);
            log.info("Transaction {} completed", tx.getTransactionId());
        } catch (Exception e) {
            log.error("Transaction {} failed: {}", tx.getTransactionId(), e.getMessage());
            failTransaction(tx, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void debitAccount(String accountNumber, String idempotencyKey, BigDecimal amount, String description) {
        Map<String, Object> body = new HashMap<>();
        body.put("idempotencyKey", idempotencyKey);
        body.put("amount", amount);
        body.put("description", description != null ? description : "Debit");
        accountServiceWebClient.post()
                .uri("/accounts/{accountNumber}/debit", accountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    private void creditAccount(String accountNumber, String idempotencyKey, BigDecimal amount, String description) {
        Map<String, Object> body = new HashMap<>();
        body.put("idempotencyKey", idempotencyKey);
        body.put("amount", amount);
        body.put("description", description != null ? description : "Credit");
        accountServiceWebClient.post()
                .uri("/accounts/{accountNumber}/credit", accountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    private void failTransaction(Transaction tx, String reason) {
        tx.setStatus(TransactionStatus.FAILED);
        tx.setProcessedAt(LocalDateTime.now());
        transactionRepository.save(tx);
        log.warn("Transaction {} failed: {}", tx.getTransactionId(), reason);
    }
}
