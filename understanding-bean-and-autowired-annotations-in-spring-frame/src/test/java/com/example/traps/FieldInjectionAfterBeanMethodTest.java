package com.example.traps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.userlib.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class FieldInjectionAfterBeanMethodTest {

    static class ReportJob {

        @Autowired
        UserRepository userRepository;
    }

    @Configuration
    static class Config {

        @Bean
        UserRepository userRepository() {
            return new UserRepository("Ana");
        }

        @Bean
        ReportJob reportJob() {
            ReportJob job = new ReportJob();
            job.userRepository = new UserRepository("Set by hand");
            return job;
        }
    }

    @Test
    void springOverwritesTheFieldAfterTheBeanMethodReturns() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            assertThat(context.getBean(ReportJob.class).userRepository.findAll()).containsExactly("Ana");
        }
    }
}
