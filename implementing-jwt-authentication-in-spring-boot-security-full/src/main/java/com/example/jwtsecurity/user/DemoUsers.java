package com.example.jwtsecurity.user;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("demo")
public class DemoUsers {

    @Bean
    CommandLineRunner createDemoUsers(AppUserRepository users, PasswordEncoder encoder) {
        return args -> {
            users.save(new AppUser("user", encoder.encode("password"), "USER"));
            users.save(new AppUser("admin", encoder.encode("password"), "ADMIN"));
        };
    }
}
