package com.tuum.core_banking_system.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.constant.Direction;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TransactionDto(
    UUID id,
    UUID accountId,
    BigDecimal amount,
    Currency currency,
    Direction direction,
    String description,
    BigDecimal balanceAfter
) {}
