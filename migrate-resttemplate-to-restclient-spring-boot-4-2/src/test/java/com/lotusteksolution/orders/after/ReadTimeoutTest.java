package com.lotusteksolution.orders.after;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.http.HttpTimeoutException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.ResourceAccessException;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@SpringBootTest(properties = "spring.http.clients.read-timeout=200ms")
class ReadTimeoutTest {

    // Accepts connections but never answers.
    private static final ServerSocket SILENT_SERVER = openSocket();

    @Autowired
    InventoryClient client;

    @DynamicPropertySource
    static void inventoryUrl(DynamicPropertyRegistry registry) {
        registry.add("inventory.base-url",
                () -> "http://localhost:" + SILENT_SERVER.getLocalPort());
    }

    @Test
    @Timeout(10)
    void thePropertyReachesTheRestClient() {
        assertThatExceptionOfType(ResourceAccessException.class)
                .isThrownBy(() -> client.getStock("KB-42"))
                .withCauseInstanceOf(HttpTimeoutException.class);
    }

    @AfterAll
    static void close() throws IOException {
        SILENT_SERVER.close();
    }

    private static ServerSocket openSocket() {
        try {
            return new ServerSocket(0, 50, InetAddress.getByName("localhost"));
        }
        catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
