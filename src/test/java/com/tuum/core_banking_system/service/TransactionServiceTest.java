package com.tuum.core_banking_system.service;

import com.tuum.core_banking_system.exception.AccountNotFoundException;
import com.tuum.core_banking_system.exception.CurrencyNotSupportedException;
import com.tuum.core_banking_system.mapper.TransactionMapperStruct;
import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.constant.Direction;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import com.tuum.core_banking_system.model.data.Transaction;
import com.tuum.core_banking_system.model.dto.CreateTransactionDto;
import com.tuum.core_banking_system.model.dto.TransactionDto;
import com.tuum.core_banking_system.mq.EventPublisher;
import com.tuum.core_banking_system.mybatis.AccountMyBatisMapper;
import com.tuum.core_banking_system.mybatis.TransactionMyBatisMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.tuum.core_banking_system.factory.TestDataFactory.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

  @Mock
  private TransactionMyBatisMapper transactionMapper;

  @Mock
  private AccountMyBatisMapper accountMapper;

  @Mock
  private TransactionMapperStruct mapperStruct;

  @Mock
  private EventPublisher eventPublisher;

  @Captor
  private ArgumentCaptor<Balance> balanceCaptor;

  @Captor
  private ArgumentCaptor<Transaction> transactionCaptor;

  @InjectMocks
  private TransactionService service;

  @Test
  @DisplayName("create(): should update balance, persist transaction, publish event and return mapped DTO")
  void create_success() {
    Account account = account().build();
    account.setBalances(List.of(balance().build()));
    CreateTransactionDto request = createTransactionDto().build();

    TransactionDto expectedTransactionDto = transactionDto().build();

    when(accountMapper.findAccountWithBalances(TEST_ACCOUNT_ID)).thenReturn(account);
    when(mapperStruct.toDto(any(Transaction.class))).thenReturn(expectedTransactionDto);
    when(accountMapper.updateBalance(any(Balance.class))).thenReturn(1);

    TransactionDto actualTransactionDto = service.create(request);

    verify(accountMapper).updateBalance(balanceCaptor.capture());
    Balance updated = balanceCaptor.getValue();
    assertThat(updated.getAccountId()).isEqualTo(TEST_ACCOUNT_ID);
    assertThat(updated.getCurrency()).isEqualTo(Currency.USD);
    assertThat(updated.getAvailableAmount()).isEqualByComparingTo("100.00");

    verify(transactionMapper).insert(transactionCaptor.capture());
    Transaction persisted = transactionCaptor.getValue();
    assertThat(persisted.getId()).isNotNull();
    assertThat(persisted.getAccountId()).isEqualTo(TEST_ACCOUNT_ID);
    assertThat(persisted.getAmount()).isEqualByComparingTo("100.00");
    assertThat(persisted.getCurrency()).isEqualTo(Currency.USD);
    assertThat(persisted.getDirection()).isEqualTo(Direction.IN);
    assertThat(persisted.getBalanceAfter()).isEqualByComparingTo("100.00");

    verify(eventPublisher).publishTransactionCreated(any(Transaction.class));

    assertThat(actualTransactionDto).isEqualTo(expectedTransactionDto);
  }

  @Test
  @DisplayName("create(): should throw AccountNotFoundException when account does not exist")
  void create_accountNotFound() {
    when(accountMapper.findAccountWithBalances(TEST_ACCOUNT_ID)).thenReturn(null);

    assertThrows(AccountNotFoundException.class, () -> service.create(createTransactionDto().build()));

    verify(accountMapper, never()).updateBalance(any());
    verify(transactionMapper, never()).insert(any());
    verify(eventPublisher, never()).publishTransactionCreated(any());
    verify(mapperStruct, never()).toDto(any());
  }

  @Test
  @DisplayName("create(): should throw CurrencyNotSupportedException when account lacks requested currency")
  void create_currencyNotSupported() {
    Account account = account().build();

    account.setBalances(List.of(balance().build()));
    when(accountMapper.findAccountWithBalances(TEST_ACCOUNT_ID)).thenReturn(account);

    CreateTransactionDto request = createTransactionDto().currency(Currency.EUR).build();

    assertThrows(CurrencyNotSupportedException.class, () -> service.create(request));

    verify(accountMapper, never()).updateBalance(any());
    verify(transactionMapper, never()).insert(any());
    verify(eventPublisher, never()).publishTransactionCreated(any());
    verify(mapperStruct, never()).toDto(any());
  }

  @Test
  @DisplayName("getByAccount(): should return mapped list when account exists")
  void getByAccount_success() {
    Account account = account().build();
    account.setBalances(List.of(balance().build()));
    when(accountMapper.findAccountWithBalances(TEST_ACCOUNT_ID)).thenReturn(account);

    List<Transaction> transactions = List.of(transaction().build());
    when(transactionMapper.findByAccount(TEST_ACCOUNT_ID)).thenReturn(transactions);

    List<TransactionDto> expectedTransactions = List.of(transactionDtoWithoutBalance()
        .id(transactions.getFirst().getId())
        .build());
    when(mapperStruct.toDtoListWithoutBalance(transactions)).thenReturn(expectedTransactions);

    List<TransactionDto> actualTransactions = service.getByAccount(TEST_ACCOUNT_ID);

    verify(accountMapper).findAccountWithBalances(TEST_ACCOUNT_ID);
    verify(transactionMapper).findByAccount(TEST_ACCOUNT_ID);
    verify(mapperStruct).toDtoListWithoutBalance(transactions);
    assertThat(actualTransactions).isEqualTo(expectedTransactions);
  }
}
