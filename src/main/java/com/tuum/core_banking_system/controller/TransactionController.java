package com.tuum.core_banking_system.controller;

import com.tuum.core_banking_system.model.dto.CreateTransactionDto;
import com.tuum.core_banking_system.model.dto.TransactionDto;
import com.tuum.core_banking_system.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

  private final TransactionService transactionService;

  @PostMapping
  public ResponseEntity<TransactionDto> create(@Valid @RequestBody CreateTransactionDto createTransactionDto) {
    return ResponseEntity.ok(transactionService.create(createTransactionDto));
  }

  @GetMapping("/account/{accountId}")
  public ResponseEntity<List<TransactionDto>> getByAccount(@PathVariable UUID accountId) {
    return ResponseEntity.ok(transactionService.getByAccount(accountId));
  }
}

