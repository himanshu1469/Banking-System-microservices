package com.personal.bankingsystem.accountservice.controller;

import com.personal.bankingsystem.accountservice.dto.AccountRequestDTO;
import com.personal.bankingsystem.accountservice.dto.AccountResponseDTO;
import com.personal.bankingsystem.accountservice.model.Account;
import com.personal.bankingsystem.accountservice.model.AccountType;
import com.personal.bankingsystem.accountservice.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/accounts")
public class AccountController {
    @Autowired
    private AccountService accountService;

    @GetMapping
    public List<AccountResponseDTO> getAllAccounts() {
        return accountService.getAllAccounts().stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> getAccountById(@PathVariable Long id) {
        Optional<Account> account = accountService.getAccountById(id);
        return account.map(value -> ResponseEntity.ok(toResponseDTO(value)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public List<AccountResponseDTO> getAccountsByCustomerId(@PathVariable Long customerId) {
        return accountService.getAccountsByCustomerId(customerId).stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(@RequestBody AccountRequestDTO requestDTO) {
        Account account = Account.builder()
                .customerId(requestDTO.getCustomerId())
                .accountType(AccountType.valueOf(requestDTO.getAccountType()))
                .balance(requestDTO.getInitialBalance())
                .build();
        Account saved = accountService.createAccount(account);
        return ResponseEntity.ok(toResponseDTO(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<AccountResponseDTO> updateBalance(@PathVariable String accountNumber, @RequestBody BigDecimal newBalance) {
        Account updated = accountService.updateBalance(accountNumber, newBalance);
        return ResponseEntity.ok(toResponseDTO(updated));
    }

    private AccountResponseDTO toResponseDTO(Account account) {
        AccountResponseDTO dto = new AccountResponseDTO();
        dto.setId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setCustomerId(account.getCustomerId());
        dto.setAccountType(account.getAccountType().name());
        dto.setBalance(account.getBalance());
        dto.setStatus(account.getStatus().name());
        dto.setCreatedAt(account.getCreatedAt());
        return dto;
    }
} 