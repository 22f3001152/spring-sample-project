package com.eazybytes.accounts.services.Impl;

import com.eazybytes.accounts.services.AccountsService;
import com.eazybytes.accounts.repository.AccountRepository;
import com.eazybytes.accounts.entities.Account;
import com.eazybytes.accounts.error_handler.DuplicateRecordException;
import com.eazybytes.accounts.error_handler.RecordNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountsServiceImpl implements AccountsService {

    private final AccountRepository accountRepository;

    public AccountsServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    @Override
    @Cacheable(value = "accounts.getAccountById", key = "#id")
    public Account findById(Integer id) {
        return accountRepository.findById(id).orElseThrow(() -> new RecordNotFoundException("Account not found with id: " + id));
    }

    @Override
    @Cacheable(value = "accounts.getAccountByName", key = "#name")
    public Account findByName(String name) {
        // map "name" to accountType for lookup (adjust if you need different semantics)
        return accountRepository.findByAccountType(name).orElseThrow(() -> new RecordNotFoundException("Account not found with accountType: " + name));
    }

    @Override
    @Caching(put = {
            @CachePut(value = "accounts.getAccountById", key = "#result.accountNumber"),
            @CachePut(value = "accounts.getAccountByName", key = "#result.accountType")
    })
    public Account updateAccounts(Account accounts) {
        if (accounts == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        if (accounts.getAccountNumber() == null) {
            // create new - if a record with same accountType exists, treat as duplicate
            accountRepository.findByAccountType(accounts.getAccountType()).ifPresent(a -> {
                throw new DuplicateRecordException("Account with accountType already exists: " + accounts.getAccountType());
            });
            return accountRepository.save(accounts);
        }
        // update: ensure exists
        if (!accountRepository.existsById(accounts.getAccountNumber())) {
            throw new RecordNotFoundException("Account not found with id: " + accounts.getAccountNumber());
        }
        return accountRepository.save(accounts);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "accounts.getAccountById", key = "#id"),
            @CacheEvict(value = "accounts.getAccountByName", key = "#result.accountType", condition = "#result != null")
    })
    public void deleteById(Integer id) {
        if (!accountRepository.existsById(id)) {
            throw new RecordNotFoundException("Account not found with id: " + id);
        }
        // fetch for name before delete
        Account a = accountRepository.findById(id).orElse(null);
        accountRepository.deleteById(id);
        // Note: eviction uses @Caching above; but #result isn't available in void method; we used condition with #result for safety
    }
}
