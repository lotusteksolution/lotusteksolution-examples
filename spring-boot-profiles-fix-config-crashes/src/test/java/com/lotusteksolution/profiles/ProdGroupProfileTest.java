package com.lotusteksolution.profiles;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("prod")
class ProdGroupProfileTest {

    @Autowired
    private AppSettings settings;

    @Autowired
    private StorageClient storageClient;

    @Autowired
    private ProfileInspector inspector;

    @Test
    void expandsProdProfileGroupAndWiresCloudStorage() {
        assertThat(inspector.activeProfiles())
                .containsExactly("prod", "prod-db", "prod-storage");
        assertThat(inspector.matches("prod & prod-storage")).isTrue();

        assertThat(settings.environment()).isEqualTo("prod");
        assertThat(settings.databaseUrl()).isEqualTo("jdbc:postgresql://db.internal:5432/orders_prod");
        assertThat(settings.poolSize()).isEqualTo(30);
        assertThat(settings.storageBucket()).isEqualTo("s3://reports-prod-us-east");
        assertThat(settings.verboseLogging()).isFalse();

        assertThat(storageClient).isInstanceOf(CloudStorageClient.class);
        assertThat(storageClient.describeTarget()).isEqualTo("cloud:s3://reports-prod-us-east");
    }
}
