package com.personal.bankingsystem.transactionservice.service;

import com.personal.bankingsystem.transactionservice.model.Transaction;
import com.personal.bankingsystem.transactionservice.model.TransactionStatus;
import com.personal.bankingsystem.transactionservice.model.TransactionType;
import com.personal.bankingsystem.transactionservice.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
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

    public Transaction createTransaction(Transaction transaction) {
        transaction.setStatus(TransactionStatus.PENDING);
        Transaction saved = transactionRepository.save(transaction);
        
        // Publish transaction event to Kafka
        publishTransactionEvent(saved);
        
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

    private void publishTransactionEvent(Transaction transaction) {
        kafkaTemplate.send("transaction-events", transaction);
    }
} 