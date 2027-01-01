package com.lotustek.orders;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedOrders(OrderRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Order(1L, "Mechanical Keyboard", new BigDecimal("129.00")));
                repository.save(new Order(2L, "USB-C Dock", new BigDecimal("89.50")));
            }
        };
    }
}
