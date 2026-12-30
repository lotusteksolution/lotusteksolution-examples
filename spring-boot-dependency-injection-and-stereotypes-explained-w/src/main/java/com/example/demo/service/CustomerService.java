package com.example.demo.service;

import java.util.Optional;

import com.example.demo.repository.Customer;
import com.example.demo.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    public Optional<Customer> find(long id) {
        return customers.findById(id);
    }
}
