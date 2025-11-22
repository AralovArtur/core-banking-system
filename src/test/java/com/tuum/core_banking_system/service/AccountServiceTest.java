package com.tuum.core_banking_system.service;

import com.tuum.core_banking_system.exception.AccountNotFoundException;
import com.tuum.core_banking_system.mapper.AccountMapperStruct;
import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import com.tuum.core_banking_system.model.dto.AccountDto;
import com.tuum.core_banking_system.model.dto.CreateAccountDto;
import com.tuum.core_banking_system.mq.EventPublisher;
import com.tuum.core_banking_system.mybatis.AccountMyBatisMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static com.tuum.core_banking_system.factory.TestDataFactory.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

  @Mock
  private AccountMyBatisMapper myBatisMapper;

  @Mock
  private AccountMapperStruct mapperStruct;

  @Mock
  private EventPublisher eventPublisher;

  @Captor
  private ArgumentCaptor<Account> accountCaptor;

  @Captor
  private ArgumentCaptor<Balance> balanceCaptor;

  @InjectMocks
  private AccountService service;

  @Test
  @DisplayName("create(): should persist account, balances, publish event and return mapped DTO")
  void create_success() {
    CreateAccountDto request = createAccountDto().build();
    AccountDto expectedAccountDto = accountDto().build();
    when(mapperStruct.toDto(any(Account.class))).thenReturn(expectedAccountDto);

    AccountDto actualAccountDto = service.create(request);

    verify(myBatisMapper).insertAccount(accountCaptor.capture());
    Account persisted = accountCaptor.getValue();
    assertThat(persisted.getCustomerId()).isEqualTo(TEST_CUSTOMER_ID);
    assertThat(persisted.getId()).isNotNull();

    verify(myBatisMapper, times(2)).insertBalance(balanceCaptor.capture());
    List<Balance> insertedBalances = balanceCaptor.getAllValues();
    assertThat(insertedBalances).hasSize(2);
    assertThat(insertedBalances).extracting(Balance::getCurrency)
        .containsExactlyInAnyOrder(Currency.EUR, Currency.USD);
    assertThat(insertedBalances).allSatisfy(b -> {
      assertThat(b.getId()).isNotNull();
      assertThat(b.getAccountId()).isEqualTo(persisted.getId());
      assertThat(b.getAvailableAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    });

    verify(eventPublisher).publishAccountCreated(any(Account.class));

    assertThat(actualAccountDto).isEqualTo(expectedAccountDto);
  }

  @Test
  @DisplayName("get(): should return mapped DTO when account exists")
  void get_success() {
    Account account = account().build();
    account.setBalances(List.of(balance().build()));

    AccountDto expectedAccountDto = accountDto().build();
    when(myBatisMapper.findAccountWithBalances(TEST_ACCOUNT_ID)).thenReturn(account);
    when(mapperStruct.toDto(account)).thenReturn(expectedAccountDto);

    AccountDto accountDto = service.get(TEST_ACCOUNT_ID);

    verify(myBatisMapper).findAccountWithBalances(TEST_ACCOUNT_ID);
    verify(mapperStruct).toDto(account);
    assertThat(accountDto).isEqualTo(expectedAccountDto);
  }

  @Test
  @DisplayName("get(): should throw AccountNotFoundException when account does not exist")
  void get_notFound() {
    when(myBatisMapper.findAccountWithBalances(TEST_ACCOUNT_ID)).thenReturn(null);

    assertThrows(AccountNotFoundException.class, () -> service.get(TEST_ACCOUNT_ID));

    verify(mapperStruct, never()).toDto(any());
  }
}
