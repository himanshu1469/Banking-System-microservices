package com.personal.bankingsystem.accountservice.repository;

import com.personal.bankingsystem.accountservice.model.IdempotentBalanceOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IdempotentBalanceOperationRepository extends JpaRepository<IdempotentBalanceOperation, Long> {
    Optional<IdempotentBalanceOperation> findByIdempotencyKey(String idempotencyKey);
}
