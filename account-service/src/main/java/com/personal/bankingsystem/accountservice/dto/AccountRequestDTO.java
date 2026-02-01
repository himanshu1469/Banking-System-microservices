package com.personal.bankingsystem.accountservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountRequestDTO {
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    @NotNull(message = "Account type is required")
    private String accountType;
    @DecimalMin(value = "0", message = "Initial balance must be non-negative")
    private BigDecimal initialBalance;
} 