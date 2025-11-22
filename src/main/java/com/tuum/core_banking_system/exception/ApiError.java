package com.tuum.core_banking_system.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ApiError {
  private OffsetDateTime timestamp;
  private int status;
  private String error;
  private String message;
  private String path;

  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  private List<FieldValidationError> validationErrors;

  @Data
  @AllArgsConstructor
  public static class FieldValidationError {
    private String field;
    private String message;
  }
}
