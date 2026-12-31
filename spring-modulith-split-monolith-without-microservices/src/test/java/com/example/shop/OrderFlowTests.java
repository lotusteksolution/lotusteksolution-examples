package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import com.example.shop.notification.EmailSender;
import com.example.shop.order.OrderPlaced;
import com.example.shop.order.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
class OrderFlowTests {

    @Autowired OrderService orders;
    @Autowired FailedEventRetry retry;
    @Autowired ApplicationEventPublisher events;
    @Autowired JdbcClient jdbc;
    @Autowired MockMvcTester mvc;
    @MockitoBean EmailSender email;

    @BeforeEach
    void cleanTables() {
        jdbc.sql("delete from event_publication").update();
        jdbc.sql("delete from orders").update();
    }

    @Test
    void aBrokenMailServerNoLongerLosesTheOrder() {
        doThrow(new IllegalStateException("Mail server is down")).when(email).send(any(), any());

        UUID id = orders.place("KEYBOARD", 1, "ann@example.com");

        await().untilAsserted(() -> assertThat(eventStatus()).isEqualTo("FAILED"));
        assertThat(jdbc.sql("select id from orders").query(UUID.class).single()).isEqualTo(id);

        doNothing().when(email).send(any(), any());
        retry.retry();

        await().untilAsserted(() -> assertThat(eventStatus()).isEqualTo("COMPLETED"));
    }

    @Test
    void anEventPublishedOutsideATransactionGetsStuck() {
        events.publishEvent(new OrderPlaced(UUID.randomUUID(), "bob@example.com"));

        verify(email, after(1000).never()).send(any(), any());
        assertThat(eventStatus()).isEqualTo("PUBLISHED");

        retry.retry();

        verify(email, after(1000).never()).send(any(), any());
    }

    @Test
    void ordersComeInOverHttp() {
        assertThat(postOrder(1)).hasStatus(201);
        verify(email, timeout(5000)).send(eq("ann@example.com"), any());

        assertThat(postOrder(5000)).hasStatus(409);
    }

    private MvcTestResult postOrder(int quantity) {
        return mvc.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sku": "KEYBOARD", "quantity": %d, "email": "ann@example.com"}
                        """.formatted(quantity))
                .exchange();
    }

    private String eventStatus() {
        return jdbc.sql("select status from event_publication").query(String.class).single();
    }
}
