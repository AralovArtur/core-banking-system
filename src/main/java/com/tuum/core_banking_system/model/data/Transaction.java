package com.tuum.core_banking_system.model.data;

import com.tuum.core_banking_system.model.constant.Currency;
import com.tuum.core_banking_system.model.constant.Direction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
  private UUID id;
  private UUID accountId;
  private BigDecimal amount;
  private Currency currency;
  private Direction direction;
  private String description;
  private OffsetDateTime createdAt;
  private BigDecimal balanceAfter;
}
