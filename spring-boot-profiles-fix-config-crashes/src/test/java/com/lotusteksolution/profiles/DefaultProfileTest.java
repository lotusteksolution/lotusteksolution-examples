package com.lotusteksolution.profiles;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DefaultProfileTest {

    @Autowired
    private AppSettings settings;

    @Autowired
    private StorageClient storageClient;

    @Autowired
    private ProfileInspector inspector;

    @Test
    void fallsBackToConfiguredDefaultProfileWhenNoneIsActive() {
        assertThat(inspector.activeProfiles()).isEmpty();
        assertThat(inspector.effectiveProfiles()).containsExactly("dev");
        assertThat(inspector.matches("dev")).isTrue();

        assertThat(settings.environment()).isEqualTo("dev");
        assertThat(settings.databaseUrl()).isEqualTo("jdbc:h2:mem:devdb");
        assertThat(settings.poolSize()).isEqualTo(5);
        assertThat(settings.verboseLogging()).isTrue();

        assertThat(storageClient).isInstanceOf(LocalStorageClient.class);
        assertThat(storageClient.describeTarget()).isEqualTo("local:./tmp-reports");
    }
}
