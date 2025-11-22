package com.tuum.core_banking_system.model.dto;

import com.tuum.core_banking_system.model.constant.Country;
import com.tuum.core_banking_system.model.constant.Currency;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

import lombok.Builder;

@Builder
public record CreateAccountDto(

    @NotNull
    UUID customerId,

    @NotNull
    Country country,

    List<Currency> currencies
) {}
