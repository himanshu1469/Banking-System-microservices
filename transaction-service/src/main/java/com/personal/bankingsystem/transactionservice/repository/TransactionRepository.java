package com.personal.bankingsystem.transactionservice.repository;

import com.personal.bankingsystem.transactionservice.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
    List<Transaction> findByCustomerId(Long customerId);
    List<Transaction> findByFromAccountNumber(String fromAccountNumber);
    List<Transaction> findByToAccountNumber(String toAccountNumber);
    List<Transaction> findByCustomerIdAndCreatedAtBetween(Long customerId, LocalDateTime startDate, LocalDateTime endDate);
    List<Transaction> findByStatus(com.personal.bankingsystem.transactionservice.model.TransactionStatus status);
} 