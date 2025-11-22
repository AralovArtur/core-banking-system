package com.tuum.core_banking_system.config;

import com.tuum.core_banking_system.mybatis.handler.UUIDTypeHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
@MapperScan("com.tuum.core_banking_system.mybatis")
public class MyBatisConfig {
  @Bean
  public ConfigurationCustomizer typeHandlerCustomizer() {
    return configuration -> configuration.getTypeHandlerRegistry()
        .register(UUID.class, UUIDTypeHandler.class);
  }
}
