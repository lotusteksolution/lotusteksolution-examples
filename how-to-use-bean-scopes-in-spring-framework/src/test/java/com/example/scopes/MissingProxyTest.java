package com.example.scopes;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Scope;

import static org.assertj.core.api.Assertions.assertThat;

// No @SpringBootTest here: it binds a mock request to the test thread and hides the error.
class MissingProxyTest {

    @Scope("request") // no proxyMode
    static class RawRequestInfo {
    }

    static class NeedsRequestInfo {
        NeedsRequestInfo(RawRequestInfo info) {
        }
    }

    @Test
    void requestBeanWithoutProxyStopsTheStartup() {
        new WebApplicationContextRunner()
                .withUserConfiguration(RawRequestInfo.class, NeedsRequestInfo.class)
                .run(context -> assertThat(context).getFailure()
                        .hasMessageContaining("Scope 'request' is not active for the current thread"));
    }
}
