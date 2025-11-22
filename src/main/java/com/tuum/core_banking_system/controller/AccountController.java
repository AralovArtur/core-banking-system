package com.tuum.core_banking_system.controller;

import com.tuum.core_banking_system.model.dto.AccountDto;
import com.tuum.core_banking_system.model.dto.CreateAccountDto;
import com.tuum.core_banking_system.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

  private final AccountService accountService;

  @PostMapping
  public ResponseEntity<AccountDto> create(@Valid @RequestBody CreateAccountDto createAccountDto) {
    return ResponseEntity.ok(accountService.create(createAccountDto));
  }

  @GetMapping("/{id}")
  public ResponseEntity<AccountDto> get(@PathVariable UUID id) {
    return ResponseEntity.ok(accountService.get(id));
  }
}

