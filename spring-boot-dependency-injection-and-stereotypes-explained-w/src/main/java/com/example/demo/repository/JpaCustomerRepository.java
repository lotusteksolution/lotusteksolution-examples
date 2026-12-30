package com.example.demo.repository;

import java.util.Optional;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class JpaCustomerRepository implements CustomerRepository {

    private final EntityManager entityManager;

    public JpaCustomerRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Customer add(Customer customer) {
        entityManager.persist(customer);
        entityManager.flush(); // run the INSERT now, so a duplicate email fails here
        return customer;
    }

    @Override
    public Optional<Customer> findById(long id) {
        return Optional.ofNullable(entityManager.find(Customer.class, id));
    }
}
