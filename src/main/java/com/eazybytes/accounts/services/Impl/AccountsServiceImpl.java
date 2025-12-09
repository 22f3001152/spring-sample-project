package com.eazybytes.accounts.services.Impl;

import com.eazybytes.accounts.services.AccountsService;
import com.eazybytes.accounts.repository.AccountRepository;
import com.eazybytes.accounts.entities.Account;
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
    public Account findById(Integer id) {
        return accountRepository.findById(id).orElse(null);
    }

    @Override
    public Account findByName(String name) {
        // map "name" to accountType for lookup (adjust if you need different semantics)
        return accountRepository.findByAccountType(name).orElse(null);
    }

    @Override
    public Account updateAccounts(Account accounts) {
        if (accounts == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        if (accounts.getAccountNumber() == null) {
            // create new
            return accountRepository.save(accounts);
        }
        return accountRepository.save(accounts);
    }

    @Override
    public void deleteById(Integer id) {
        accountRepository.deleteById(id);
    }
}
