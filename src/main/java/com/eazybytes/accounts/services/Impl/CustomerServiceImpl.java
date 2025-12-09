package com.eazybytes.accounts.services.Impl;

import com.eazybytes.accounts.repository.CustomerRepository;
import com.eazybytes.accounts.entities.Customer;
import com.eazybytes.accounts.services.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public Customer findById(Integer id) {
        return customerRepository.findById(id).orElse(null);
    }

    @Override
    public Customer findByName(String name) {
        return customerRepository.findByName(name).orElse(null);
    }

    @Override
    public Customer updateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer must not be null");
        }
        // create when id is null
        if (customer.getCustomerId() == null) {
            return customerRepository.save(customer);
        }
        Optional<Customer> existing = customerRepository.findById(customer.getCustomerId());
        if (existing.isPresent()) {
            return customerRepository.save(customer);
        }
        throw new IllegalStateException("Customer not found");
    }

    @Override
    public void deleteById(Integer id) {
        customerRepository.deleteById(id);
    }
}
