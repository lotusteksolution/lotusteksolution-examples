package com.example.shop;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ShopIT {

    private static Shop shop;

    @BeforeAll
    static void startEverything() throws Exception {
        shop = new Shop();
        shop.start("config-server");
        eventually("config-server", "/order-service/default", "200", "shop.currency");
        shop.start("eureka-server");
        eventually("eureka-server", "/eureka/apps", "200", "applications");
        shop.start("user-service");
        shop.start("order-service");
        shop.start("api-gateway");
    }

    @AfterAll
    static void stopEverything() {
        shop.close();
    }

    @Test
    @Order(1)
    void gatewayRoutesToBothServices() {
        eventually("api-gateway", "/users", "200", "Alice");
        eventually("api-gateway", "/orders", "200", "Keyboard", "80 EUR", "Alice");
    }

    @Test
    @Order(2)
    void ordersStillWorkWhenUserServiceDies() throws Exception {
        int failuresBefore = failedCalls();
        shop.kill("user-service");

        assertThat(shop.get("api-gateway", "/orders")).startsWith("200").contains("Keyboard", "unavailable");
        assertThat(failedCalls()).as("one failed call is counted once").isEqualTo(failuresBefore + 1);

        for (int i = 0; i < 10; i++) {
            assertThat(shop.get("api-gateway", "/orders")).startsWith("200").contains("Keyboard", "unavailable");
        }
        assertThat(shop.get("order-service", "/actuator/circuitbreakers")).contains("\"state\":\"OPEN\"");
    }

    @Test
    @Order(3)
    void namesComeBackWhenUserServiceRestarts() throws Exception {
        shop.start("user-service");

        eventually("api-gateway", "/orders", "200", "Alice");
    }

    private static int failedCalls() {
        Matcher matcher = Pattern.compile("\"failedCalls\":(\\d+)")
                .matcher(shop.get("order-service", "/actuator/circuitbreakers"));
        assertThat(matcher.find()).as("circuit breaker is reported by actuator").isTrue();
        return Integer.parseInt(matcher.group(1));
    }

    private static void eventually(String service, String path, String status, String... parts) {
        await().atMost(Duration.ofSeconds(90)).pollInterval(Duration.ofMillis(500)).untilAsserted(() ->
                assertThat(shop.get(service, path)).startsWith(status).contains(parts));
    }
}
