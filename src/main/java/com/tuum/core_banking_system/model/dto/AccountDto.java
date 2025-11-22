package com.tuum.core_banking_system.model.dto;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record AccountDto(
    UUID id,
    UUID customerId,
    List<BalanceDto> balances
) {}
