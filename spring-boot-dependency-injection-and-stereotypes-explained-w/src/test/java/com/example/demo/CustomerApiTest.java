package com.example.demo;

import com.example.demo.controller.CustomerController.NewCustomer;
import com.example.demo.repository.Customer;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.service.CustomerService;
import com.example.demo.service.RegisterCustomer;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class CustomerApiTest {

    @Autowired
    RestTestClient client;

    @Test
    void readsACustomer(@Autowired RegisterCustomer registerCustomer) {
        long id = registerCustomer.register("Alice", "alice@example.com").getId();

        client.get().uri("/api/customers/{id}", id)
                .exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Alice");
    }

    @Test
    void writingWithoutTheUseCaseHasNoTransaction(@Autowired CustomerRepository repository) {
        assertThatThrownBy(() -> repository.add(new Customer("Dan", "dan@example.com")))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasMessageContaining("No EntityManager with actual transaction available");
    }

    @Test
    void duplicateEmailIsAConflict() {
        NewCustomer bob = new NewCustomer("Bob", "bob@example.com");
        client.post().uri("/api/customers").body(bob).exchange().expectStatus().isCreated();

        client.post().uri("/api/customers").body(bob).exchange().expectStatus().isEqualTo(409);
    }

    @Test
    void springWrapsTheRepositoryAndTheUseCaseButNotTheService(@Autowired CustomerRepository repository,
            @Autowired RegisterCustomer useCase, @Autowired CustomerService service) {
        assertThat(AopUtils.isAopProxy(repository)).isTrue();
        assertThat(AopUtils.isAopProxy(useCase)).isTrue();
        assertThat(AopUtils.isAopProxy(service)).isFalse();
    }
}
