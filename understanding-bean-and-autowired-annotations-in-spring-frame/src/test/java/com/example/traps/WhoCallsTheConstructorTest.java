package com.example.traps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.userlib.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

class WhoCallsTheConstructorTest {

    static class PurgeJob {

        final UserRepository userRepository;

        @Autowired
        PurgeJob(@Qualifier("archivedUsers") UserRepository userRepository) {
            this.userRepository = userRepository;
        }
    }

    @Configuration
    static class Repositories {

        @Bean
        @Primary
        UserRepository liveUsers() {
            return new UserRepository("Ana", "Minh");
        }

        @Bean
        UserRepository archivedUsers() {
            return new UserRepository("Old Bob");
        }
    }

    @Configuration
    static class BrokenConfig {

        @Bean
        PurgeJob purgeJob(UserRepository userRepository) {
            return new PurgeJob(userRepository);
        }
    }

    @Configuration
    static class RenamedParameterConfig {

        @Bean
        PurgeJob purgeJob(UserRepository archivedUsers) {
            return new PurgeJob(archivedUsers);
        }
    }

    @Configuration
    static class FixedConfig {

        @Bean
        PurgeJob purgeJob(@Qualifier("archivedUsers") UserRepository userRepository) {
            return new PurgeJob(userRepository);
        }
    }

    @Test
    void springCallsTheConstructor_soItsAnnotationsWork() {
        // Registering the class directly is what component scanning does for a @Service
        assertThat(usersToPurge(PurgeJob.class)).isEqualTo("[Old Bob]");
    }

    @Test
    void yourBeanMethodCallsTheConstructor_soItsAnnotationsAreIgnored() {
        assertThat(usersToPurge(BrokenConfig.class)).isEqualTo("[Ana, Minh]");
    }

    @Test
    void renamingTheParameterDoesNotBeatPrimary() {
        assertThat(usersToPurge(RenamedParameterConfig.class)).isEqualTo("[Ana, Minh]");
    }

    @Test
    void qualifierOnTheBeanMethodParameterWorks() {
        assertThat(usersToPurge(FixedConfig.class)).isEqualTo("[Old Bob]");
    }

    private static String usersToPurge(Class<?> howToCreatePurgeJob) {
        try (var context = new AnnotationConfigApplicationContext(Repositories.class, howToCreatePurgeJob)) {
            return context.getBean(PurgeJob.class).userRepository.findAll().toString();
        }
    }
}
