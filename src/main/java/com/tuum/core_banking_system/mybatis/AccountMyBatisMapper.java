package com.tuum.core_banking_system.mybatis;

import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Balance;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.UUID;

@Mapper
public interface AccountMyBatisMapper {

  @Insert("""
        INSERT INTO account (id, customer_id, country)
        VALUES (#{id}, #{customerId}, #{country})
    """)
  void insertAccount(Account account);

  @Insert("""
        INSERT INTO balance (id, account_id, currency, available_amount)
        VALUES (#{id}, #{accountId}, #{currency}, #{availableAmount})
    """)
  void insertBalance(Balance balance);

  @Update("""
        UPDATE balance
        SET available_amount = #{availableAmount}
        WHERE id = #{id}
    """)
  int updateBalance(Balance balance);

  @Select("""
        SELECT id AS a_id, customer_id, country
        FROM account
        WHERE id = #{id}
    """)
  @Results(id = "AccountWithBalances", value = {
      @Result(property = "id", column = "a_id"),
      @Result(property = "customerId", column = "customer_id"),
      @Result(property = "country", column = "country"),
      @Result(property = "balances", javaType = List.class,
          column = "a_id",
          many = @Many(select = "findBalancesByAccount"))
  })
  Account findAccountWithBalances(UUID id);

  @SuppressWarnings("unused")
  @Select("""
        SELECT id, account_id, currency, available_amount
        FROM balance
        WHERE account_id = #{accountId}
    """)
  List<Balance> findBalancesByAccount(UUID accountId);
}
