package com.example.demo.controller;

import com.example.demo.repository.Customer;
import com.example.demo.service.CustomerService;
import com.example.demo.service.RegisterCustomer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final RegisterCustomer registerCustomer;

    public CustomerController(CustomerService customerService, RegisterCustomer registerCustomer) {
        this.customerService = customerService;
        this.registerCustomer = registerCustomer;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> get(@PathVariable long id) {
        return ResponseEntity.of(customerService.find(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@RequestBody NewCustomer body) {
        return registerCustomer.register(body.name(), body.email());
    }

    public record NewCustomer(String name, String email) {
    }
}
