package com.eazybytes.accounts.controller;

import com.eazybytes.accounts.entities.Account;
import com.eazybytes.accounts.services.AccountsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@Validated
public class AccountsController {

    private final AccountsService accountsService;

    public AccountsController(AccountsService accountsService) {
        this.accountsService = accountsService;
    }

    @GetMapping
    public ResponseEntity<List<Account>> listAll() {
        return ResponseEntity.ok(accountsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getById(@PathVariable Integer id) {
        Account a = accountsService.findById(id);
        if (a == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(a);
    }

    @GetMapping("/by-name")
    public ResponseEntity<Account> getByName(@RequestParam String name) {
        Account a = accountsService.findByName(name);
        if (a == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(a);
    }

    @PostMapping
    public ResponseEntity<Account> create(@RequestBody Account account) {
        Account created = accountsService.updateAccounts(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Account> update(@PathVariable Integer id, @RequestBody Account account) {
        Account existing = accountsService.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        account.setAccountNumber(id);
        Account updated = accountsService.updateAccounts(account);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        Account existing = accountsService.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        accountsService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
