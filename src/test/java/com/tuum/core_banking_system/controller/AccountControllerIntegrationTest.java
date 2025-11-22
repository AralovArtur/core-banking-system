package com.tuum.core_banking_system.controller;

import com.tuum.core_banking_system.config.RabbitConfig;
import com.tuum.core_banking_system.factory.TestDataFactory;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import com.tuum.core_banking_system.model.dto.AccountDto;
import com.tuum.core_banking_system.model.dto.CreateAccountDto;
import com.tuum.core_banking_system.mybatis.AccountMyBatisMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

import static com.tuum.core_banking_system.factory.TestDataFactory.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountControllerIntegrationTest extends BaseControllerIntegrationTest {

  @Autowired
  protected AccountMyBatisMapper accountMyBatisMapper;

  @BeforeEach
  void setupTestData() {
    persistAccount();
    persistBalance();
  }

  @Test
  void createAccount_persistsAndPublishesEvent() throws Exception {
    CreateAccountDto request = TestDataFactory.createAccountDto().build();

    AccountDto response = postAndParse("/api/accounts", request, AccountDto.class);
    assertThat(response.id()).isNotNull();
    assertThat(response.customerId()).isEqualTo(request.customerId());
    assertThat(response.balances()).isNotNull();
    assertThat(response.balances().size()).isEqualTo(request.currencies().size());

    Account accountEvent = receiveEvent(RabbitConfig.ACCOUNT_EVENTS_QUEUE, Duration.ofSeconds(5), Account.class);
    assertThat(accountEvent.getId()).isEqualTo(response.id());
    assertThat(accountEvent.getCustomerId()).isEqualTo(response.customerId());
  }

  @Test
  void getAccount_returnsPersistedAccount() throws Exception {
    AccountDto response = getAndParse("/api/accounts/" + TEST_ACCOUNT_ID, AccountDto.class);
    assertThat(response.id()).isEqualTo(TEST_ACCOUNT_ID);
    assertThat(response.customerId()).isEqualTo(TEST_CUSTOMER_ID);
    assertThat(response.balances()).hasSize(1);
  }

  private void persistAccount() {
    Account account = TestDataFactory.account().build();
    accountMyBatisMapper.insertAccount(account);
  }

  private void persistBalance() {
    Balance balance = TestDataFactory.balance().build();
    accountMyBatisMapper.insertBalance(balance);
  }
}
