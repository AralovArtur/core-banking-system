package com.tuum.core_banking_system.model.data;

import com.tuum.core_banking_system.model.constant.Currency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Balance {
  private UUID id;
  private UUID accountId;
  private Currency currency;
  private BigDecimal availableAmount;
}
