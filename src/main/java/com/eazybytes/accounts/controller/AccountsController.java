package com.eazybytes.accounts.controller;

import com.eazybytes.accounts.dto.request.AccountRequest;
import com.eazybytes.accounts.entities.Account;
import com.eazybytes.accounts.services.AccountsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/accounts")
@Validated
public class AccountsController {


    private final AccountsService accountsService;

    @Autowired
    public AccountsController(AccountsService accountsService) {
        this.accountsService = accountsService;
    }

    @GetMapping
    public ResponseEntity<List<Account>> listAll() {
        return ResponseEntity.ok(accountsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(accountsService.findById(id));
    }

    @GetMapping("/by-name")
    public ResponseEntity<Account> getByName(@RequestParam String name) {
        return ResponseEntity.ok(accountsService.findByName(name));
    }

    @PostMapping
    public ResponseEntity<Account> create(@Valid @RequestBody AccountRequest request) {
        Account account = new Account();
        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setBranchAddress(request.getBranchAddress());
        account.setCreatedAt(LocalDate.now());
        // createdBy left null or set by service if needed
        Account created = accountsService.updateAccounts(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Account> update(@PathVariable Integer id, @Valid @RequestBody AccountRequest request) {
        Account account = new Account();
        account.setAccountNumber(id);
        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setBranchAddress(request.getBranchAddress());
        account.setUpdatedAt(LocalDate.now());
        Account updated = accountsService.updateAccounts(account);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        accountsService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
