package com.example.demo;

import java.util.Optional;

import com.example.demo.controller.CustomerController.NewCustomer;
import com.example.demo.repository.Customer;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.service.RegisterCustomer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.generate-unique-name=true")
@AutoConfigureRestTestClient
@Import(RepositorySwapTest.ComponentCustomerRepository.class)
class RepositorySwapTest {

    // Same code as JpaCustomerRepository. Only the stereotype is different.
    @Component
    @Primary
    static class ComponentCustomerRepository implements CustomerRepository {

        private final EntityManager entityManager;

        ComponentCustomerRepository(EntityManager entityManager) {
            this.entityManager = entityManager;
        }

        @Override
        public Customer add(Customer customer) {
            entityManager.persist(customer);
            entityManager.flush();
            return customer;
        }

        @Override
        public Optional<Customer> findById(long id) {
            return Optional.ofNullable(entityManager.find(Customer.class, id));
        }
    }

    @Test
    void duplicateEmailBecomesAServerError(@Autowired RestTestClient client) {
        NewCustomer bob = new NewCustomer("Bob", "bob@example.com");
        client.post().uri("/api/customers").body(bob).exchange().expectStatus().isCreated();

        client.post().uri("/api/customers").body(bob).exchange().expectStatus().isEqualTo(500);
    }

    @Test
    void theRawHibernateExceptionLeaksOut(@Autowired RegisterCustomer registerCustomer) {
        registerCustomer.register("Carol", "carol@example.com");

        Throwable error = catchThrowable(() -> registerCustomer.register("Carol", "carol@example.com"));

        assertThat(error)
                .isInstanceOf(org.hibernate.exception.ConstraintViolationException.class)
                .isNotInstanceOf(DataAccessException.class);
    }
}
