package com.eazybytes.accounts.services.Impl;

import com.eazybytes.accounts.repository.CustomerRepository;
import com.eazybytes.accounts.entities.Customer;
import com.eazybytes.accounts.services.CustomerService;
import com.eazybytes.accounts.error_handler.DuplicateRecordException;
import com.eazybytes.accounts.error_handler.RecordNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CacheManager cacheManager;

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository, CacheManager cacheManager) {
        this.customerRepository = customerRepository;
        this.cacheManager = cacheManager;
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    @Cacheable(value = "customers.getCustomerById", key = "#id")
    public Customer findById(Integer id) {
        return customerRepository.findById(id).orElseThrow(() -> new RecordNotFoundException("Customer not found with id: " + id));
    }

    @Override
    @Cacheable(value = "customers.getCustomerByName", key = "#name")
    public Customer findByName(String name) {
        return customerRepository.findByName(name).orElseThrow(() -> new RecordNotFoundException("Customer not found with name: " + name));
    }

    @Override
    @Caching(put = {
            @CachePut(value = "customers.getCustomerById", key = "#result.customerId"),
            @CachePut(value = "customers.getCustomerByName", key = "#result.name")
    })
    public Customer updateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer must not be null");
        }
        // create when id is null
        if (customer.getCustomerId() == null) {
            // if same name exists, duplicate
            customerRepository.findByName(customer.getName()).ifPresent(c -> {
                throw new DuplicateRecordException("Customer with name already exists: " + customer.getName());
            });
            return customerRepository.save(customer);
        }
        Optional<Customer> existing = customerRepository.findById(customer.getCustomerId());
        if (existing.isPresent()) {
            return customerRepository.save(customer);
        }
        throw new RecordNotFoundException("Customer not found with id: " + customer.getCustomerId());
    }

    @Override
    public void deleteById(Integer id) {
        if (!customerRepository.existsById(id)) {
            throw new RecordNotFoundException("Customer not found with id: " + id);
        }
        // fetch the customer so we can evict name-based cache after deletion
        Customer c = customerRepository.findById(id).orElse(null);
        customerRepository.deleteById(id);
        // evict id-based cache
        Cache idCache = cacheManager.getCache("customers.getCustomerById");
        if (idCache != null) {
            idCache.evict(id);
        }
        // evict name-based cache if we have the name
        if (c != null && c.getName() != null) {
            Cache nameCache = cacheManager.getCache("customers.getCustomerByName");
            if (nameCache != null) {
                nameCache.evict(c.getName());
            }
        }
    }
}
