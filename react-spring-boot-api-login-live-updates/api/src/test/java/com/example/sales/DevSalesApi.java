package com.example.sales;

import org.springframework.boot.SpringApplication;

/** Starts the API together with a throwaway PostgreSQL: mvn spring-boot:test-run */
class DevSalesApi {

  public static void main(String[] args) {
    SpringApplication.from(SalesApiApplication::main).with(EmbeddedDatabase.class).run(args);
  }
}
