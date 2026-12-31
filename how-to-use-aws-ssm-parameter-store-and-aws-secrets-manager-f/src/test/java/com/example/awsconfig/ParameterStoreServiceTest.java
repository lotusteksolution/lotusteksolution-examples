package com.example.awsconfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.ParameterNotFoundException;

class ParameterStoreServiceTest {

    private static final String FLAG = "/myapp/feature/newCheckout";

    private final FakeAws aws = new FakeAws();
    private final AtomicLong clock = new AtomicLong();
    private SsmClient ssm;
    private ParameterStoreService service;

    @BeforeEach
    void setUp() {
        ssm = SsmClient.builder().region(Region.US_EAST_1).endpointOverride(URI.create(aws.url())).build();
        service = new ParameterStoreService(ssm, clock::get, Duration.ofMinutes(1));
        aws.parameters.put(FLAG, "true");
    }

    @AfterEach
    void tearDown() {
        ssm.close();
        aws.close();
    }

    @Test
    void aHundredReadsCostOneCall() {
        for (int i = 0; i < 100; i++) {
            assertThat(service.get(FLAG)).isEqualTo("true");
        }
        assertThat(aws.parameterCalls).hasValue(1);
    }

    @Test
    void picksUpAChangeAfterTheRefreshInterval() throws Exception {
        service.get(FLAG);
        aws.parameters.put(FLAG, "false");
        clock.addAndGet(Duration.ofMinutes(2).toNanos());

        // This read returns the old value and starts a refresh in the background
        assertThat(service.get(FLAG)).isEqualTo("true");
        waitUntilFlagIs("false");
    }

    @Test
    void keepsTheLastGoodValueWhenAwsFails() throws Exception {
        service.get(FLAG);
        aws.down = true;
        clock.addAndGet(Duration.ofMinutes(2).toNanos());

        service.get(FLAG);
        while (aws.parameterCalls.get() < 2) {
            Thread.sleep(10);
        }
        assertThat(service.get(FLAG)).isEqualTo("true");
    }

    @Test
    void readsPastTheTenPerPageLimit() {
        for (int i = 0; i < 12; i++) {
            aws.parameters.put("/myapp/limits/p" + i, "v" + i);
        }
        assertThat(service.getByPath("/myapp/limits")).hasSize(12);
        assertThat(aws.pathCalls).hasValue(2);
    }

    @Test
    void aMissingParameterIsAClearError() {
        assertThatThrownBy(() -> service.get("/myapp/typo")).isInstanceOf(ParameterNotFoundException.class);
    }

    private void waitUntilFlagIs(String expected) throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (!service.get(FLAG).equals(expected) && System.nanoTime() < deadline) {
            Thread.sleep(10);
        }
        assertThat(service.get(FLAG)).isEqualTo(expected);
    }
}
