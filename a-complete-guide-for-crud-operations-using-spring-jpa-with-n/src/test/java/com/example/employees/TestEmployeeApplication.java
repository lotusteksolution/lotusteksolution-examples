package com.example.employees;

import org.springframework.boot.SpringApplication;

/** Runs the app with its own PostgreSQL: mvn spring-boot:test-run */
public class TestEmployeeApplication {

    public static void main(String[] args) {
        SpringApplication.from(EmployeeApplication::main).with(PostgresConfig.class).run(args);
    }
}
