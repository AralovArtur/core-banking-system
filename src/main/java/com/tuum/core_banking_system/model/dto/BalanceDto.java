package com.tuum.core_banking_system.model.dto;

import com.tuum.core_banking_system.model.constant.Currency;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record BalanceDto(
    BigDecimal availableAmount,
    Currency currency
) {}
