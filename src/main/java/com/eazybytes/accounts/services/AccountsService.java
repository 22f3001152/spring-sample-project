package com.eazybytes.accounts.services;

import com.eazybytes.accounts.entities.Account;
import java.util.List;

public interface AccountsService {

    List<Account> findAll();
    Account findById(Integer id);
    Account findByName(String name);
    Account updateAccounts(Account accounts);
    void deleteById(Integer id);
}
