package com.example.traps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.app.UserService;
import com.example.userlib.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@ExtendWith(OutputCaptureExtension.class)
class MissingBeanTest {

    static class CachedUserRepository extends UserRepository {

        CachedUserRepository() {
            super("Ana");
        }
    }

    static class CacheCleaner {

        CacheCleaner(CachedUserRepository repository) {
        }
    }

    @Configuration
    static class HidesTheRealType {

        @Bean
        CacheCleaner cacheCleaner(CachedUserRepository repository) {
            return new CacheCleaner(repository);
        }

        @Bean
        UserRepository userRepository() {
            return new CachedUserRepository();
        }
    }

    @Configuration
    static class ShowsTheRealType {

        @Bean
        CacheCleaner cacheCleaner(CachedUserRepository repository) {
            return new CacheCleaner(repository);
        }

        @Bean
        CachedUserRepository userRepository() {
            return new CachedUserRepository();
        }
    }

    @Test
    void askingForABeanNobodyMadeStopsStartup(CapturedOutput output) {
        assertThatThrownBy(() -> SpringApplication.run(UserService.class))
                .hasRootCauseInstanceOf(NoSuchBeanDefinitionException.class);

        assertThat(output).contains("Parameter 0 of constructor in com.example.app.UserService "
                + "required a bean of type 'com.example.userlib.UserRepository' that could not be found.");
    }

    @Test
    void springOnlySeesTheDeclaredReturnType() {
        assertThatThrownBy(() -> new AnnotationConfigApplicationContext(HidesTheRealType.class))
                .hasRootCauseInstanceOf(NoSuchBeanDefinitionException.class);

        try (var context = new AnnotationConfigApplicationContext(ShowsTheRealType.class)) {
            assertThat(context.getBean(CacheCleaner.class)).isNotNull();
        }
    }
}
