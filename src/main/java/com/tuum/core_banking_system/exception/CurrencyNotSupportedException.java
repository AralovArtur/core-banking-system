package com.tuum.core_banking_system.exception;

public class CurrencyNotSupportedException extends RuntimeException {

  public CurrencyNotSupportedException(String message) {
    super(message);
  }
}
