package com.tuum.core_banking_system.mapper;

import com.tuum.core_banking_system.model.dto.AccountDto;
import com.tuum.core_banking_system.model.dto.BalanceDto;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapperStruct extends BaseMapper<Account, AccountDto> {

  @Override
  AccountDto toDto(Account account);

  @Override
  List<AccountDto> toDtoList(List<Account> accounts);

  BalanceDto toBalanceDto(Balance balance);
}
