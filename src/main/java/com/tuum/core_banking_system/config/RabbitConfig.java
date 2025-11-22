package com.tuum.core_banking_system.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  public static final String ACCOUNT_EVENTS_QUEUE = "account.events";
  public static final String TRANSACTION_EVENTS_QUEUE = "transaction.events";

  @Bean
  public Queue accountQueue() {
    return new Queue(ACCOUNT_EVENTS_QUEUE, true);
  }

  @Bean
  public Queue transactionQueue() {
    return new Queue(TRANSACTION_EVENTS_QUEUE, true);
  }

  @Bean
  public MessageConverter messageConverter() {
    return new Jackson2JsonMessageConverter();
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(messageConverter());
    return template;
  }
}
