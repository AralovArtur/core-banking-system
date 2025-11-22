package com.tuum.core_banking_system.model.dto;

import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.constant.Direction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record CreateTransactionDto(
    @NotNull UUID accountId,
    @NotNull @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be positive") BigDecimal amount,
    @NotNull Currency currency,
    @NotNull Direction direction,
    @NotBlank(message = "Description must not be blank") String description
) {}
