package com.personal.bankingsystem.transactionservice.service;

import com.personal.bankingsystem.transactionservice.model.Transaction;
import com.personal.bankingsystem.transactionservice.model.TransactionStatus;
import com.personal.bankingsystem.transactionservice.model.TransactionType;
import com.personal.bankingsystem.transactionservice.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    public Optional<Transaction> getTransactionByTransactionId(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId);
    }

    public List<Transaction> getTransactionsByCustomerId(Long customerId) {
        return transactionRepository.findByCustomerId(customerId);
    }

    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) {
        List<Transaction> fromTransactions = transactionRepository.findByFromAccountNumber(accountNumber);
        List<Transaction> toTransactions = transactionRepository.findByToAccountNumber(accountNumber);
        fromTransactions.addAll(toTransactions);
        return fromTransactions;
    }

    /**
     * Idempotent create: if idempotencyKey is provided and already exists, returns existing transaction.
     */
    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        if (transaction.getIdempotencyKey() != null && !transaction.getIdempotencyKey().isBlank()) {
            Optional<Transaction> existing = transactionRepository.findByIdempotencyKey(transaction.getIdempotencyKey());
            if (existing.isPresent()) {
                log.info("Idempotent replay: returning existing transaction for key {}", transaction.getIdempotencyKey());
                return existing.get();
            }
        }
        transaction.setStatus(TransactionStatus.PENDING);
        Transaction saved = transactionRepository.save(transaction);

        try {
            SendResult<String, Object> result = kafkaTemplate.send("transaction-events", saved.getTransactionId(), saved).get();
            log.info("Published transaction event for {} to partition {}", saved.getTransactionId(), result.getRecordMetadata().partition());
        } catch (Exception e) {
            log.error("Failed to publish transaction event for {}, transaction remains PENDING", saved.getTransactionId(), e);
            // Transaction stays PENDING; can be retried via processTransaction or consumer will not see it
        }
        return saved;
    }

    public Transaction processTransaction(String transactionId) {
        Optional<Transaction> transactionOpt = transactionRepository.findByTransactionId(transactionId);
        if (transactionOpt.isPresent()) {
            Transaction transaction = transactionOpt.get();
            transaction.setStatus(TransactionStatus.COMPLETED);
            transaction.setProcessedAt(LocalDateTime.now());
            return transactionRepository.save(transaction);
        }
        throw new RuntimeException("Transaction not found");
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }
} 