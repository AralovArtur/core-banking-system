package com.tuum.core_banking_system.mybatis;

import com.tuum.core_banking_system.model.data.Transaction;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.UUID;

@Mapper
public interface TransactionMyBatisMapper {

  @Insert("""
        INSERT INTO transaction (
            id, account_id, amount, currency, direction, description, balance_after, created_at
        ) VALUES (
            #{id}, #{accountId}, #{amount}, #{currency}, #{direction}, #{description},
            #{balanceAfter}, #{createdAt}
        )
    """)
  void insert(Transaction tx);

  @Select("""
        SELECT id, account_id, amount, currency, direction, description, balance_after, created_at
        FROM transaction
        WHERE account_id = #{accountId}
        ORDER BY created_at DESC
    """)
  List<Transaction> findByAccount(UUID accountId);
}
