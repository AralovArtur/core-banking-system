package com.tuum.core_banking_system.mapper;

import java.util.List;

public interface BaseMapper<S, T> {
  T toDto(S entity);
  List<T> toDtoList(List<S> entities);
}
