package com.example.app;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    CommandLineRunner printUsers(UserService userService, PurgeService purgeService) {
        return args -> {
            System.out.println(userService.getUserInfo());
            System.out.println(purgeService.nextBatch());
        };
    }
}
