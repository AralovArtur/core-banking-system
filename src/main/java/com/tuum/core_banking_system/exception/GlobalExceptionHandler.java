package com.tuum.core_banking_system.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
    List<ApiError.FieldValidationError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
        .map(this::toFieldValidationError)
        .collect(Collectors.toList());

    ApiError body = baseError(HttpStatus.BAD_REQUEST, "Validation failed", req)
        .validationErrors(fieldErrors)
        .build();
    log.error("Validation failed: errorsCount={} path={}", fieldErrors.size(), req.getRequestURI());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
    List<ApiError.FieldValidationError> errors = ex.getConstraintViolations().stream()
        .map(this::toFieldValidationError)
        .collect(Collectors.toList());

    ApiError body = baseError(HttpStatus.BAD_REQUEST, "Constraint violation", req)
        .validationErrors(errors)
        .build();
    log.error("Constraint violation: errorsCount={} path={}", errors.size(), req.getRequestURI());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> handleJsonParseError(HttpMessageNotReadableException ex, HttpServletRequest req) {
    String message = "Invalid request format";

    Throwable cause = ex.getCause();
    if (cause instanceof InvalidFormatException ife && ife.getTargetType() != null && ife.getTargetType().isEnum()) {
      String field = null;
      try {
        if (!ife.getPath().isEmpty() && ife.getPath().getFirst() != null) {
          field = ife.getPath().getFirst().getFieldName();
        }
      } catch (Exception ignored) {
      }

      Object invalidValObj = ife.getValue();
      String invalidValue = invalidValObj != null ? invalidValObj.toString() : "null";
      Class<?> enumType = ife.getTargetType();
      String allowedValues = Arrays.toString(enumType.getEnumConstants());

      if (field == null || field.isBlank()) {
        message = String.format("Invalid enum value '%s'. Allowed values are %s", invalidValue, allowedValues);
      } else {
        message = String.format(
            "Invalid value '%s' for field '%s'. Allowed values are %s",
            invalidValue,
            field,
            allowedValues
        );
      }
    }

    ApiError body = baseError(HttpStatus.BAD_REQUEST, message, req).build();
    log.error("Request body parse error: message='{}' path={}", message, req.getRequestURI());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler(AccountNotFoundException.class)
  public ResponseEntity<ApiError> handleNotFound(AccountNotFoundException ex, HttpServletRequest req) {
    ApiError body = baseError(HttpStatus.NOT_FOUND, ex.getMessage(), req).build();
    log.error("Not found: message='{}' path={}", ex.getMessage(), req.getRequestURI());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }

  @ExceptionHandler({IllegalArgumentException.class, CurrencyNotSupportedException.class})
  public ResponseEntity<ApiError> handleBadRequest(RuntimeException ex, HttpServletRequest req) {
    ApiError body = baseError(HttpStatus.BAD_REQUEST, ex.getMessage(), req).build();
    log.error(
        "Bad request: type={} message='{}' path={}",
        ex.getClass().getSimpleName(),
        ex.getMessage(),
        req.getRequestURI()
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler({IllegalStateException.class, InsufficientFundsException.class})
  public ResponseEntity<ApiError> handleConflict(RuntimeException ex, HttpServletRequest req) {
    ApiError body = baseError(HttpStatus.CONFLICT, ex.getMessage(), req).build();
    log.error(
        "Conflict: type={} message='{}' path={}",
        ex.getClass().getSimpleName(),
        ex.getMessage(),
        req.getRequestURI()
    );
    return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
    ApiError body = baseError(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", req).build();
    log.error(
        "Unexpected error: type={} message='{}' path={}",
        ex.getClass().getSimpleName(),
        ex.getMessage(),
        req.getRequestURI()
    );
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
  }

  private ApiError.FieldValidationError toFieldValidationError(FieldError fe) {
    return new ApiError.FieldValidationError(fe.getField(), fe.getDefaultMessage());
  }

  private ApiError.FieldValidationError toFieldValidationError(ConstraintViolation<?> cv) {
    String fieldPath = cv.getPropertyPath() != null ? cv.getPropertyPath().toString() : "";
    return new ApiError.FieldValidationError(fieldPath, cv.getMessage());
  }

  private ApiError.ApiErrorBuilder baseError(HttpStatus status, String message, HttpServletRequest req) {
    return ApiError.builder()
        .timestamp(OffsetDateTime.now())
        .status(status.value())
        .error(status.getReasonPhrase())
        .message(message)
        .path(req.getRequestURI());
  }
}
