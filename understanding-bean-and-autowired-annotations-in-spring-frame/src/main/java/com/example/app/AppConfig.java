package com.example.app;

import com.example.userlib.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AppConfig {

    @Bean
    @Primary
    public UserRepository liveUsers() {
        return new UserRepository("Ana", "Minh");
    }

    @Bean
    public UserRepository archivedUsers() {
        return new UserRepository("Old Bob", "Old Eve", "Old Sam");
    }

    @Bean
    public PurgeService purgeService(@Qualifier("archivedUsers") UserRepository userRepository) {
        return new PurgeService(userRepository, 2);
    }
}
