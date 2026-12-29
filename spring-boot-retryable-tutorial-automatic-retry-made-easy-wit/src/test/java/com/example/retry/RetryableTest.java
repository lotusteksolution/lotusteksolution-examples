package com.example.retry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "carrier.retry.delay=10ms",
        "carrier.retry.jitter=2ms",
        "spring.http.clients.read-timeout=300ms"
})
class RetryableTest {

    static final StubCarrier carrier = new StubCarrier();

    @DynamicPropertySource
    static void carrierUrl(DynamicPropertyRegistry registry) {
        registry.add("carrier.base-url", carrier::baseUrl);
    }

    @Autowired
    ShippingService shippingService;

    @Test
    void retriesUntilTheCarrierRecovers() {
        carrier.respondWith(503, 503);

        ShippingRate rate = shippingService.rateFor("10001");

        assertThat(rate.price()).isEqualByComparingTo("4.50");
        assertThat(rate.estimated()).isFalse();
        assertThat(carrier.calls()).isEqualTo(3);
    }

    @Test
    void maxRetriesOfThreeMeansFourCallsThenTheFallback() {
        carrier.respondWith(503, 503, 503, 503, 503);

        ShippingRate rate = shippingService.rateFor("10001");

        assertThat(rate.estimated()).isTrue();
        assertThat(carrier.calls()).isEqualTo(4);
    }

    @Test
    void doesNotRetryClientErrors() {
        carrier.respondWith(404);

        assertThatThrownBy(() -> shippingService.rateFor("00000"))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
        assertThat(carrier.calls()).isEqualTo(1);
    }

    @Test
    void retriesWhenTheCarrierHangs() {
        carrier.respondWith(StubCarrier.HANG);

        ShippingRate rate = shippingService.rateFor("10001");

        assertThat(rate.estimated()).isFalse();
        assertThat(carrier.calls()).isEqualTo(2);
    }
}
