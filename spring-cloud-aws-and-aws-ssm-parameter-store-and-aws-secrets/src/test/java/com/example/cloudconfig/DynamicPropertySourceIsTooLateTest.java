package com.example.cloudconfig;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Two fake AWS servers show which endpoint the import really uses. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:late")
class DynamicPropertySourceIsTooLateTest {

    private static final FakeAws EARLY = fakeAws("1");
    private static final FakeAws LATE = fakeAws("2");

    static {
        System.setProperty("spring.cloud.aws.endpoint", EARLY.url());
    }

    @DynamicPropertySource
    static void endpoint(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.aws.endpoint", LATE::url);
    }

    @AfterAll
    static void stopAws() {
        System.clearProperty("spring.cloud.aws.endpoint");
        EARLY.close();
        LATE.close();
    }

    @Test
    void theImportNeverSeesTheDynamicEndpoint(@Autowired Environment env, @Autowired MyAppProperties properties) {
        // The dynamic property wins in the finished environment...
        assertThat(env.getProperty("spring.cloud.aws.endpoint")).isEqualTo(LATE.url());
        // ...but the parameters were already loaded from the other server
        assertThat(properties.checkout().maxItems()).isEqualTo(1);
    }

    private static FakeAws fakeAws(String maxItems) {
        return new FakeAws()
                .parameter("/myapp/feature/newCheckout", "true")
                .parameter("/myapp/checkout/maxItems", maxItems)
                .secret("myapp/database/credentials", """
                        {"username": "dbuser", "password": "s3cret"}""");
    }
}
