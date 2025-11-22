package com.tuum.core_banking_system.mapper;

import com.tuum.core_banking_system.model.dto.TransactionDto;
import com.tuum.core_banking_system.model.data.Transaction;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionMapperStruct extends BaseMapper<Transaction, TransactionDto> {

  @Mapping(target = "balanceAfter", source = "balanceAfter")
  TransactionDto toDto(Transaction transaction);

  @Mapping(target = "balanceAfter", ignore = true)
  @Named("withoutBalance")
  TransactionDto toDtoWithoutBalance(Transaction transaction);

  @IterableMapping(qualifiedByName = "withoutBalance")
  List<TransactionDto> toDtoListWithoutBalance(List<Transaction> transactions);
}
