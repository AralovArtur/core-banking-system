package com.tuum.core_banking_system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.testcontainers.shaded.org.awaitility.Awaitility.await;

@Testcontainers
public abstract class BaseControllerIntegrationTest {

  @Container
  @SuppressWarnings("resource")
  protected static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
      .withDatabaseName("bank")
      .withUsername("bank")
      .withPassword("bank");

  @Container
  protected static final RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-alpine");

  @DynamicPropertySource
  static void registerProps(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);

    registry.add("spring.rabbitmq.host", rabbit::getHost);
    registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
    registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
    registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);
  }

  @Autowired
  protected MockMvc mockMvc;

  @Autowired
  protected ObjectMapper objectMapper;

  @Autowired
  protected RabbitTemplate rabbitTemplate;

  protected <T> T postAndParse(String url, Object body, Class<T> responseType) throws Exception {
    String responseJson = mockMvc.perform(
            MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
        )
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    return objectMapper.readValue(responseJson, responseType);
  }

  protected <T> T getAndParse(String url, Class<T> responseType) throws Exception {
    String responseJson = mockMvc.perform(
            MockMvcRequestBuilders.get(url)
        )
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    return objectMapper.readValue(responseJson, responseType);
  }

  protected <T> T receiveEvent(String queue, Duration timeout, Class<T> eventType) {
    final Object[] result = {null};
    await().atMost(timeout.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS)
        .until(() -> {
          result[0] = rabbitTemplate.receiveAndConvert(queue);
          return result[0] != null;
        });

    assertThat(result[0]).isInstanceOf(eventType);
    return eventType.cast(result[0]);
  }
}
