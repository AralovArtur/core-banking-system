package com.tuum.core_banking_system.controller;

import com.tuum.core_banking_system.config.RabbitConfig;
import com.tuum.core_banking_system.factory.TestDataFactory;
import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.constant.Direction;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Transaction;
import com.tuum.core_banking_system.model.dto.CreateTransactionDto;
import com.tuum.core_banking_system.model.dto.TransactionDto;
import com.tuum.core_banking_system.mybatis.AccountMyBatisMapper;
import com.tuum.core_banking_system.mybatis.TransactionMyBatisMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import static com.tuum.core_banking_system.factory.TestDataFactory.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TransactionControllerIntegrationTest extends BaseControllerIntegrationTest {

  @Autowired
  private TransactionMyBatisMapper transactionMapper;

  @Autowired
  protected AccountMyBatisMapper accountMyBatisMapper;

  @BeforeEach
  void setupTestData() {
    persistAccount();
    persistBalance();
    persistTransaction();
  }

  @Test
  void createTransaction_persistsAndPublishesEvent() throws Exception {
    CreateTransactionDto request = TestDataFactory.createTransactionDto().build();

    TransactionDto response = postAndParse("/api/transactions", request, TransactionDto.class);
    assertThat(response.id()).isNotNull();
    assertThat(response.amount()).isEqualByComparingTo("100.00");
    assertThat(response.currency()).isEqualTo(Currency.USD);
    assertThat(response.direction()).isEqualTo(Direction.IN);
    assertThat(response.description()).isEqualTo("Initial deposit");
    assertThat(response.balanceAfter()).isEqualByComparingTo("100.00");

    Transaction event = receiveEvent(RabbitConfig.TRANSACTION_EVENTS_QUEUE, Duration.ofSeconds(5), Transaction.class);
    assertThat(event.getId()).isEqualTo(response.id());
    assertThat(event.getBalanceAfter()).isEqualByComparingTo("100.00");
  }

  @Test
  void getTransactionsByAccount_returnsPersistedTransactions() throws Exception {
    TransactionDto[] list = getAndParse("/api/transactions/account/" + TEST_ACCOUNT_ID, TransactionDto[].class);
    List<TransactionDto> transactions = Arrays.asList(list);
    assertThat(transactions).isNotEmpty();
    assertThat(transactions.stream().map(TransactionDto::direction).toList())
        .contains(Direction.IN);
  }

  private void persistAccount() {
    Account account = TestDataFactory.account().build();
    accountMyBatisMapper.insertAccount(account);
  }

  private void persistBalance() {
    TestDataFactory.balance().build();
    accountMyBatisMapper.insertBalance(TestDataFactory.balance().build());
  }

  private void persistTransaction() {
    Transaction transaction = TestDataFactory.transaction().build();
    transactionMapper.insert(transaction);
  }
}
