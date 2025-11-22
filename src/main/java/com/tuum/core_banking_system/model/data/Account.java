package com.tuum.core_banking_system.model.data;

import com.tuum.core_banking_system.model.constant.Country;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {
  private UUID id;
  private UUID customerId;
  private Country country;
  private List<Balance> balances;
}
