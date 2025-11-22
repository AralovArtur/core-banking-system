package com.tuum.core_banking_system.service;

import com.tuum.core_banking_system.model.dto.CreateAccountDto;
import com.tuum.core_banking_system.model.dto.AccountDto;
import com.tuum.core_banking_system.mapper.AccountMapperStruct;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.factory.AccountFactory;
import com.tuum.core_banking_system.mq.EventPublisher;
import com.tuum.core_banking_system.mybatis.AccountMyBatisMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.tuum.core_banking_system.exception.AccountNotFoundException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

  private final AccountMyBatisMapper myBatisMapper;
  private final AccountMapperStruct mapperStruct;
  private final EventPublisher eventPublisher;

  @Transactional
  public AccountDto create(CreateAccountDto request) {
    log.info("Creating account for customerId={} with currencies={}", request.customerId(), request.currencies());
    Account account = AccountFactory.buildAccount(request);
    myBatisMapper.insertAccount(account);

    account.setBalances(createBalances(account.getId(), request.currencies()));

    eventPublisher.publishAccountCreated(account);

    log.info("Account created and event published. accountId={}", account.getId());

    return mapperStruct.toDto(account);
  }

  public AccountDto get(UUID accountId) {
    log.info("Fetching account. accountId={}", accountId);
    Account account = myBatisMapper.findAccountWithBalances(accountId);
    if (account == null) {
      throw new AccountNotFoundException("Account not found: " + accountId);
    }
    log.info("Account fetched. accountId={} balancesCount={}", accountId, account.getBalances() != null ?
        account.getBalances().size() : 0);
    return mapperStruct.toDto(account);
  }

  private List<Balance> createBalances(UUID accountId, List<Currency> currencies) {
    return currencies.stream()
        .map(currency -> AccountFactory.buildBalance(accountId, currency))
        .peek(myBatisMapper::insertBalance)
        .toList();
  }
}
