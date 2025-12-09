package com.eazybytes.accounts.services;

import com.eazybytes.accounts.entities.Customer;
import java.util.List;

public interface CustomerService {
    List<Customer> findAll();
    Customer findById(Integer id);
    Customer findByName(String name);
    Customer updateCustomer(Customer customer);
    void deleteById(Integer id);
}
