package com.personal.bankingsystem.accountservice.service;

import com.personal.bankingsystem.accountservice.model.Account;
import com.personal.bankingsystem.accountservice.model.AccountStatus;
import com.personal.bankingsystem.accountservice.model.BalanceOperationType;
import com.personal.bankingsystem.accountservice.model.IdempotentBalanceOperation;
import com.personal.bankingsystem.accountservice.repository.AccountRepository;
import com.personal.bankingsystem.accountservice.repository.IdempotentBalanceOperationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private IdempotentBalanceOperationRepository idempotentBalanceOperationRepository;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Optional<Account> getAccountById(Long id) {
        return accountRepository.findById(id);
    }

    public Optional<Account> getAccountByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public List<Account> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public Account createAccount(Account account) {
        account.setAccountNumber(generateAccountNumber());
        account.setStatus(AccountStatus.ACTIVE);
        return accountRepository.save(account);
    }

    public void deleteAccount(Long id) {
        accountRepository.deleteById(id);
    }

    /**
     * Idempotent debit: subtracts amount from account. Returns same result for duplicate idempotency key.
     */
    @Transactional
    public Account debit(String accountNumber, String idempotencyKey, BigDecimal amount, String description) {
        Optional<IdempotentBalanceOperation> existing = idempotentBalanceOperationRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return accountRepository.findByAccountNumber(existing.get().getAccountNumber())
                    .orElseThrow(() -> new IllegalStateException("Account from idempotent record not found"));
        }
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        if (account.getBalance() == null || account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        account.setBalance(account.getBalance().subtract(amount));
        account = accountRepository.save(account);
        idempotentBalanceOperationRepository.save(IdempotentBalanceOperation.builder()
                .idempotencyKey(idempotencyKey)
                .accountNumber(accountNumber)
                .operationType(BalanceOperationType.DEBIT)
                .amount(amount)
                .description(description)
                .build());
        return account;
    }

    /**
     * Idempotent credit: adds amount to account. Returns same result for duplicate idempotency key.
     */
    @Transactional
    public Account credit(String accountNumber, String idempotencyKey, BigDecimal amount, String description) {
        Optional<IdempotentBalanceOperation> existing = idempotentBalanceOperationRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return accountRepository.findByAccountNumber(existing.get().getAccountNumber())
                    .orElseThrow(() -> new IllegalStateException("Account from idempotent record not found"));
        }
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        account.setBalance(account.getBalance() == null ? amount : account.getBalance().add(amount));
        account = accountRepository.save(account);
        idempotentBalanceOperationRepository.save(IdempotentBalanceOperation.builder()
                .idempotencyKey(idempotencyKey)
                .accountNumber(accountNumber)
                .operationType(BalanceOperationType.CREDIT)
                .amount(amount)
                .description(description)
                .build());
        return account;
    }

    private String generateAccountNumber() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
} 