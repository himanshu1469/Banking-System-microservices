package com.personal.bankingsystem.accountservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stores idempotency keys for balance operations to prevent duplicate debit/credit.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "idempotent_balance_operation", indexes = {
    @Index(name = "idx_idempotency_key", unique = true, columnList = "idempotencyKey")
})
public class IdempotentBalanceOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String idempotencyKey;

    @Column(nullable = false)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    private BalanceOperationType operationType;

    private BigDecimal amount;
    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
    }
}
