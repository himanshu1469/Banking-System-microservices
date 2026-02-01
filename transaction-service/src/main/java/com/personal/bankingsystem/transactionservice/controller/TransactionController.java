package com.personal.bankingsystem.transactionservice.controller;

import com.personal.bankingsystem.transactionservice.dto.TransactionRequestDTO;
import com.personal.bankingsystem.transactionservice.dto.TransactionResponseDTO;
import com.personal.bankingsystem.transactionservice.model.Transaction;
import com.personal.bankingsystem.transactionservice.model.TransactionType;
import com.personal.bankingsystem.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    @Autowired
    private TransactionService transactionService;

    @GetMapping
    public List<TransactionResponseDTO> getAllTransactions() {
        return transactionService.getAllTransactions().stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> getTransactionById(@PathVariable Long id) {
        Optional<Transaction> transaction = transactionService.getTransactionById(id);
        return transaction.map(value -> ResponseEntity.ok(toResponseDTO(value)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/transaction-id/{transactionId}")
    public ResponseEntity<TransactionResponseDTO> getTransactionByTransactionId(@PathVariable String transactionId) {
        Optional<Transaction> transaction = transactionService.getTransactionByTransactionId(transactionId);
        return transaction.map(value -> ResponseEntity.ok(toResponseDTO(value)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public List<TransactionResponseDTO> getTransactionsByCustomerId(@PathVariable Long customerId) {
        return transactionService.getTransactionsByCustomerId(customerId).stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @GetMapping("/account/{accountNumber}")
    public List<TransactionResponseDTO> getTransactionsByAccountNumber(@PathVariable String accountNumber) {
        return transactionService.getTransactionsByAccountNumber(accountNumber).stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(@Valid @RequestBody TransactionRequestDTO requestDTO) {
        Transaction transaction = Transaction.builder()
                .idempotencyKey(requestDTO.getIdempotencyKey())
                .fromAccountNumber(requestDTO.getFromAccountNumber())
                .toAccountNumber(requestDTO.getToAccountNumber())
                .customerId(requestDTO.getCustomerId())
                .transactionType(TransactionType.valueOf(requestDTO.getTransactionType()))
                .amount(requestDTO.getAmount())
                .description(requestDTO.getDescription())
                .reference(requestDTO.getReference())
                .build();
        Transaction saved = transactionService.createTransaction(transaction);
        return ResponseEntity.ok(toResponseDTO(saved));
    }

    @PutMapping("/{transactionId}/process")
    public ResponseEntity<TransactionResponseDTO> processTransaction(@PathVariable String transactionId) {
        Transaction processed = transactionService.processTransaction(transactionId);
        return ResponseEntity.ok(toResponseDTO(processed));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    private TransactionResponseDTO toResponseDTO(Transaction transaction) {
        TransactionResponseDTO dto = new TransactionResponseDTO();
        dto.setId(transaction.getId());
        dto.setTransactionId(transaction.getTransactionId());
        dto.setIdempotencyKey(transaction.getIdempotencyKey());
        dto.setFromAccountNumber(transaction.getFromAccountNumber());
        dto.setToAccountNumber(transaction.getToAccountNumber());
        dto.setCustomerId(transaction.getCustomerId());
        dto.setTransactionType(transaction.getTransactionType().name());
        dto.setAmount(transaction.getAmount());
        dto.setDescription(transaction.getDescription());
        dto.setReference(transaction.getReference());
        dto.setStatus(transaction.getStatus().name());
        dto.setCreatedAt(transaction.getCreatedAt());
        dto.setProcessedAt(transaction.getProcessedAt());
        return dto;
    }
} 