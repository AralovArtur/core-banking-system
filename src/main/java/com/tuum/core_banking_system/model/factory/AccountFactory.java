package com.tuum.core_banking_system.model.factory;

import com.tuum.core_banking_system.model.dto.CreateAccountDto;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import com.tuum.core_banking_system.model.constant.Currency;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.util.UUID;

@UtilityClass
public class AccountFactory {

  public Account buildAccount(CreateAccountDto request) {
    return Account.builder()
        .id(UUID.randomUUID())
        .customerId(request.customerId())
        .country(request.country())
        .build();
  }

  public Balance buildBalance(UUID accountId, Currency currency) {
    return Balance.builder()
        .id(UUID.randomUUID())
        .accountId(accountId)
        .currency(currency)
        .availableAmount(BigDecimal.ZERO)
        .build();
  }
}
