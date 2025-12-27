package com.personal.bankingsystem.accountservice.repository;

import com.personal.bankingsystem.accountservice.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByCustomerId(Long customerId);
    List<Account> findByCustomerIdAndStatus(Long customerId, com.personal.bankingsystem.accountservice.model.AccountStatus status);
} 