package com.tuum.core_banking_system.mq;

import com.tuum.core_banking_system.config.RabbitConfig;
import com.tuum.core_banking_system.model.data.Account;
import com.tuum.core_banking_system.model.data.Transaction;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {

  private final RabbitTemplate rabbitTemplate;

  public EventPublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  public void publishAccountCreated(Account account) {
    rabbitTemplate.convertAndSend(RabbitConfig.ACCOUNT_EVENTS_QUEUE, account);
  }

  public void publishTransactionCreated(Transaction transaction) {
    rabbitTemplate.convertAndSend(RabbitConfig.TRANSACTION_EVENTS_QUEUE, transaction);
  }
}
