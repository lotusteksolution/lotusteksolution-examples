package com.example.demo.service;

import com.example.demo.repository.Customer;
import com.example.demo.repository.CustomerRepository;

@UseCase
public class RegisterCustomer {

    private final CustomerRepository customers;

    public RegisterCustomer(CustomerRepository customers) {
        this.customers = customers;
    }

    public Customer register(String name, String email) {
        return customers.add(new Customer(name, email));
    }
}
