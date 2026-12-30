package com.example.demo;

import com.example.demo.repository.Customer;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.service.CustomerService;
import com.example.demo.service.RegisterCustomer;
import com.example.demo.service.UseCase;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.persistence.autoconfigure.PersistenceExceptionTranslationAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import static org.assertj.core.api.Assertions.assertThat;

class StereotypeRulesTest {

    @Component
    static class PriceAsComponent {
    }

    @Service
    static class PriceAsService {
    }

    @Repository
    static final class FinalRepository {
    }

    @Component
    static final class FinalComponent {
    }

    @UseCase("signUp")
    static class NamedUseCase {
    }

    @Test
    void serviceAndComponentAreRegisteredTheSameWay() {
        try (var context = new AnnotationConfigApplicationContext(PriceAsComponent.class, PriceAsService.class)) {
            assertThat(context.getBean(PriceAsComponent.class).getClass()).isEqualTo(PriceAsComponent.class);
            assertThat(context.getBean(PriceAsService.class).getClass()).isEqualTo(PriceAsService.class);
        }
    }

    @Test
    void aFinalRepositoryStopsTheApplication() {
        ApplicationContextRunner runner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(PersistenceExceptionTranslationAutoConfiguration.class));

        runner.withUserConfiguration(FinalComponent.class)
                .run(context -> assertThat(context).hasNotFailed());

        runner.withUserConfiguration(FinalRepository.class)
                .run(context -> assertThat(context).getFailure()
                        .hasStackTraceContaining("Cannot subclass final class"));
    }

    @Test
    void customStereotypeIsScannedAndCanNameTheBean() {
        try (var context = new AnnotationConfigApplicationContext(NamedUseCase.class)) {
            assertThat(context.containsBean("signUp")).isTrue();
        }
    }

    @Test
    void constructorInjectionNeedsNoSpringInAUnitTest() {
        CustomerRepository repository = Mockito.mock(CustomerRepository.class);
        Customer alice = new Customer("Alice", "alice@example.com");
        Mockito.when(repository.findById(1)).thenReturn(java.util.Optional.of(alice));

        assertThat(new CustomerService(repository).find(1)).contains(alice);
        assertThat(new RegisterCustomer(repository)).isNotNull();
    }
}
