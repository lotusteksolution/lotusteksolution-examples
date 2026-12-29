package com.example.traps.proxy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.assertj.AssertableApplicationContext;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

class BeanMethodCallTest {

    static class ConnectionPool {
    }

    record OrderRepository(ConnectionPool pool) {
    }

    record UserRepository(ConnectionPool pool) {
    }

    @Component
    static class LiteConfig {

        @Bean
        ConnectionPool pool() {
            return new ConnectionPool();
        }

        @Bean
        OrderRepository orders() {
            return new OrderRepository(pool());
        }

        @Bean
        UserRepository users() {
            return new UserRepository(pool());
        }
    }

    @Configuration
    static class FullConfig {

        @Bean
        ConnectionPool pool() {
            return new ConnectionPool();
        }

        @Bean
        OrderRepository orders() {
            return new OrderRepository(pool());
        }

        @Bean
        UserRepository users() {
            return new UserRepository(pool());
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class ParameterConfig {

        @Bean
        ConnectionPool pool() {
            return new ConnectionPool();
        }

        @Bean
        OrderRepository orders(ConnectionPool pool) {
            return new OrderRepository(pool);
        }

        @Bean
        UserRepository users(ConnectionPool pool) {
            return new UserRepository(pool);
        }
    }

    @Test
    void componentClassCreatesThreePools() {
        run(LiteConfig.class, 3);
    }

    @Test
    void configurationClassSharesOnePool() {
        run(FullConfig.class, 1);
    }

    @Test
    void methodParametersShareOnePoolWithoutAProxy() {
        run(ParameterConfig.class, 1);
    }

    private void run(Class<?> config, int expectedPools) {
        new ApplicationContextRunner().withUserConfiguration(config)
                .run(context -> assertThat(countPools(context)).isEqualTo(expectedPools));
    }

    private long countPools(AssertableApplicationContext context) {
        return java.util.stream.Stream.of(
                        context.getBean(ConnectionPool.class),
                        context.getBean(OrderRepository.class).pool(),
                        context.getBean(UserRepository.class).pool())
                .distinct()
                .count();
    }
}
