package com.tuum.core_banking_system.factory;

import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import com.tuum.core_banking_system.model.data.Transaction;
import com.tuum.core_banking_system.model.dto.*;
import com.tuum.core_banking_system.model.constant.Country;
import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.constant.Direction;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@UtilityClass
public class TestDataFactory {

  public final UUID TEST_ACCOUNT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
  public final UUID TEST_CUSTOMER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
  public final UUID TEST_BALANCE_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");

  public Account.AccountBuilder account() {
    return Account.builder()
        .id(TEST_ACCOUNT_ID)
        .customerId(TEST_CUSTOMER_ID)
        .country(Country.US);
  }

  public Balance.BalanceBuilder balance() {
    return Balance.builder()
        .id(TEST_BALANCE_ID)
        .accountId(TEST_ACCOUNT_ID)
        .currency(Currency.USD)
        .availableAmount(BigDecimal.ZERO);
  }

  public Transaction.TransactionBuilder transaction() {
    return Transaction.builder()
        .id(UUID.randomUUID())
        .accountId(TEST_ACCOUNT_ID)
        .amount(new BigDecimal("100.00"))
        .currency(Currency.USD)
        .direction(Direction.IN)
        .description("Initial deposit")
        .balanceAfter(new BigDecimal("100.00"));
  }

  public CreateAccountDto.CreateAccountDtoBuilder createAccountDto() {
    return CreateAccountDto.builder()
        .customerId(TEST_CUSTOMER_ID)
        .country(Country.US)
        .currencies(List.of(Currency.EUR, Currency.USD));
  }

  public CreateTransactionDto.CreateTransactionDtoBuilder createTransactionDto() {
    return CreateTransactionDto.builder()
        .accountId(TEST_ACCOUNT_ID)
        .amount(new BigDecimal("100.00"))
        .currency(Currency.USD)
        .direction(Direction.IN)
        .description("Initial deposit");
  }

  public AccountDto.AccountDtoBuilder accountDto() {
    List<BalanceDto> balances = List.of(
        BalanceDto.builder()
            .currency(Currency.EUR)
            .availableAmount(BigDecimal.ZERO)
            .build(),
        BalanceDto.builder()
            .currency(Currency.USD)
            .availableAmount(BigDecimal.ZERO)
            .build()
    );

    return AccountDto.builder()
        .id(TEST_ACCOUNT_ID)
        .customerId(TEST_CUSTOMER_ID)
        .balances(balances);
  }

  public TransactionDto.TransactionDtoBuilder transactionDto() {
    return TransactionDto.builder()
        .id(TEST_ACCOUNT_ID)
        .accountId(TEST_ACCOUNT_ID)
        .amount(new BigDecimal("100.00"))
        .currency(Currency.USD)
        .direction(Direction.IN)
        .description("Initial deposit")
        .balanceAfter(new BigDecimal("100.00"));
  }

  public TransactionDto.TransactionDtoBuilder transactionDtoWithoutBalance() {
    return TransactionDto.builder()
        .id(TEST_ACCOUNT_ID)
        .accountId(TEST_ACCOUNT_ID)
        .amount(new BigDecimal("100.00"))
        .currency(Currency.USD)
        .direction(Direction.IN)
        .description("Initial deposit");
  }
}
