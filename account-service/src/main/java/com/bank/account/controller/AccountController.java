package com.bank.account.controller;
import com.bank.account.domain.Account;
import com.bank.account.repository.AccountRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.UUID;

@RestController
public class AccountController {
private final AccountRepository accountRepo;
public AccountController(AccountRepository accountRepo) {
this.accountRepo = accountRepo;
}
public record CreateAccountRequest(String ownerName, String accountType, BigDecimal initialBalance) {}
@PostMapping("/api/v1/accounts")
public ResponseEntity createAccount(@RequestBody CreateAccountRequest req) {
Account account = new Account(UUID.randomUUID(), req.ownerName(), req.accountType(), req.initialBalance(), true);
return ResponseEntity.status(201).body(accountRepo.save(account));
}
@GetMapping("/api/v1/accounts/{id}")
public ResponseEntity getAccount(@PathVariable UUID id) {
return accountRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
}
@GetMapping("/internal/accounts/{id}/active")
public boolean isAccountActive(@PathVariable UUID id) {
return accountRepo.findById(id).map(Account::isActive).orElse(false);
}
}
