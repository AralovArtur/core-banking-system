package com.tuum.core_banking_system.model.factory;

import com.tuum.core_banking_system.model.dto.CreateTransactionDto;
import com.tuum.core_banking_system.exception.InsufficientFundsException;
import com.tuum.core_banking_system.model.data.Transaction;
import com.tuum.core_banking_system.model.constant.Direction;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@UtilityClass
public class TransactionFactory {

  public Transaction buildTransaction(CreateTransactionDto request, BigDecimal balanceAfter) {
    return Transaction.builder()
        .id(UUID.randomUUID())
        .accountId(request.accountId())
        .amount(request.amount())
        .currency(request.currency())
        .direction(request.direction())
        .description(request.description())
        .balanceAfter(balanceAfter)
        .createdAt(OffsetDateTime.now())
        .build();
  }

  public BigDecimal calculateNewBalance(BigDecimal currentBalance, BigDecimal amount, Direction direction) {
    if (direction == Direction.IN) {
      return currentBalance.add(amount);
    } else {
      if (currentBalance.compareTo(amount) < 0) {
        throw new InsufficientFundsException("Insufficient funds");
      }
      return currentBalance.subtract(amount);
    }
  }
}
