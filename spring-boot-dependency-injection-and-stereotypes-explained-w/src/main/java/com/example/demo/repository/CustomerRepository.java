package com.example.demo.repository;

import java.util.Optional;

public interface CustomerRepository {

    Customer add(Customer customer);

    Optional<Customer> findById(long id);
}
