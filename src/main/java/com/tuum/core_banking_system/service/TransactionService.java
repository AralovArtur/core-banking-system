package com.tuum.core_banking_system.service;

import com.tuum.core_banking_system.model.dto.CreateTransactionDto;
import com.tuum.core_banking_system.model.dto.TransactionDto;
import com.tuum.core_banking_system.mapper.TransactionMapperStruct;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import com.tuum.core_banking_system.model.data.Transaction;
import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.exception.CurrencyNotSupportedException;
import com.tuum.core_banking_system.exception.AccountNotFoundException;
import com.tuum.core_banking_system.mq.EventPublisher;
import com.tuum.core_banking_system.mybatis.AccountMyBatisMapper;
import com.tuum.core_banking_system.mybatis.TransactionMyBatisMapper;
import com.tuum.core_banking_system.model.factory.TransactionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

  private final TransactionMyBatisMapper transactionMapper;
  private final AccountMyBatisMapper accountMapper;
  private final TransactionMapperStruct mapper;
  private final EventPublisher publisher;

  @Transactional
  public TransactionDto create(CreateTransactionDto request) {
    log.info("Creating transaction for accountId={} currency={} direction={} amount={}",
        request.accountId(), request.currency(), request.direction(), request.amount());
    Account account = findAccountOrThrow(request.accountId());

    Balance balance = findBalanceOrThrow(account, request.currency());
    BigDecimal newBalance = TransactionFactory
        .calculateNewBalance(balance.getAvailableAmount(), request.amount(), request.direction());
    updateBalance(balance, newBalance);

    Transaction transaction = TransactionFactory.buildTransaction(request, newBalance);
    transactionMapper.insert(transaction);

    publisher.publishTransactionCreated(transaction);

    log.info("Transaction created and event published. transactionId={} accountId={} newBalance={}",
        transaction.getId(), transaction.getAccountId(), transaction.getBalanceAfter());

    return mapper.toDto(transaction);
  }

  public List<TransactionDto> getByAccount(UUID accountId) {
    log.info("Fetching transactions for accountId={}", accountId);
    findAccountOrThrow(accountId);
    List<Transaction> transactions = transactionMapper.findByAccount(accountId);
    log.info("Found {} transactions for accountId={}", transactions != null ? transactions.size() : 0, accountId);
    return mapper.toDtoListWithoutBalance(transactions);
  }

  private Account findAccountOrThrow(UUID accountId) {
    Account account = accountMapper.findAccountWithBalances(accountId);
    if (account == null) {
      throw new AccountNotFoundException("Account not found: " + accountId);
    }
    return account;
  }

  private Balance findBalanceOrThrow(Account account, Currency currency) {
    return account.getBalances().stream()
        .filter(b -> b.getCurrency() == currency)
        .findFirst()
        .orElseThrow(() -> new CurrencyNotSupportedException("Account does not support currency: " + currency));
  }

  private void updateBalance(Balance balance, BigDecimal newBalance) {
    balance.setAvailableAmount(newBalance);
    if (accountMapper.updateBalance(balance) == 0) {
      throw new IllegalStateException("Failed to update balance for account: " + balance.getAccountId());
    }
  }
}
