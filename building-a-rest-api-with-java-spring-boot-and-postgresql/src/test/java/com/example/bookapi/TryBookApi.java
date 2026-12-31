package com.example.bookapi;

import org.springframework.boot.SpringApplication;

/** Runs the API with a throwaway PostgreSQL: mvn spring-boot:test-run */
public class TryBookApi {

    public static void main(String[] args) {
        SpringApplication.from(BookApiApplication::main).with(EmbeddedDatabase.class).run(args);
    }
}
