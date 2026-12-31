package com.example.awsconfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import com.github.benmanes.caffeine.cache.Ticker;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import tools.jackson.databind.json.JsonMapper;

class PasswordRotationTest {

    private static final String SECRET = "myapp/database/credentials";

    private final FakeAws aws = new FakeAws();
    private final String url = "jdbc:h2:mem:" + UUID.randomUUID();
    private Connection admin;
    private SecretsManagerClient client;
    private DbSecretService secrets;

    @BeforeEach
    void setUp() throws SQLException {
        admin = DriverManager.getConnection(url, "admin", "admin");
        execute("CREATE USER app PASSWORD 'old-password'");
        aws.putDbSecret(SECRET, "app", "old-password");
        client = SecretsManagerClient.builder()
                .region(Region.US_EAST_1).endpointOverride(URI.create(aws.url())).build();
        secrets = new DbSecretService(client, JsonMapper.builder().build(),
                Ticker.systemTicker(), Duration.ofHours(1));
    }

    @AfterEach
    void tearDown() throws SQLException {
        admin.close();
        client.close();
        aws.close();
    }

    @Test
    void aFixedPasswordKeepsWorkingAndThenBreaks() throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername("app");
        config.setPassword("old-password");
        config.setMaximumPoolSize(1);
        config.setConnectionTimeout(1_000);

        try (HikariDataSource pool = new HikariDataSource(config)) {
            rotatePassword("new-password");

            query(pool); // the open connection still works, so nothing looks wrong

            retireConnections(pool); // what maxLifetime does, 30 minutes later by default
            assertThatThrownBy(() -> query(pool))
                    .isInstanceOf(SQLException.class)
                    .hasStackTraceContaining("Wrong user name or password");
        }
    }

    @Test
    void theRotatingDataSourceSurvives() throws SQLException {
        try (HikariDataSource pool = rotatingPool()) {
            query(pool);
            assertThat(aws.secretCalls).hasValue(1);

            rotatePassword("new-password");
            retireConnections(pool);

            query(pool);
            assertThat(aws.secretCalls).hasValue(2);
        }
    }

    @Test
    void waitsOutTheGapBetweenDatabaseAndSecret() throws Exception {
        try (HikariDataSource pool = rotatingPool()) {
            // The database already has the new password, the secret does not
            execute("ALTER USER app SET PASSWORD 'new-password'");
            retireConnections(pool);

            var secretUpdate = CompletableFuture.runAsync(
                    () -> aws.putDbSecret(SECRET, "app", "new-password"),
                    CompletableFuture.delayedExecutor(1, TimeUnit.SECONDS));

            query(pool); // Hikari retries until connectionTimeout, 30 seconds by default
            secretUpdate.join();
        }
    }

    @Test
    void twentyRejectedThreadsShareOneRefresh() {
        DbCredentials rejected = secrets.get(SECRET);
        aws.putDbSecret(SECRET, "app", "new-password");

        var refreshes = IntStream.range(0, 20)
                .mapToObj(i -> CompletableFuture.supplyAsync(() -> secrets.refresh(SECRET, rejected)))
                .toList();

        assertThat(refreshes).allSatisfy(f -> assertThat(f.join().password()).isEqualTo("new-password"));
        assertThat(aws.secretCalls).hasValue(2); // the first read plus one refresh
    }

    @Test
    void anAwsFailureReachesThePoolAsSqlException() {
        aws.down = true;
        var dataSource = new RotatingSecretDataSource(url, SECRET, secrets);
        assertThatThrownBy(dataSource::getConnection)
                .isInstanceOf(SQLException.class)
                .hasMessage("Could not read secret " + SECRET);
    }

    @Test
    void thePasswordNeverReachesTheLogs() {
        assertThat(secrets.get(SECRET).toString()).doesNotContain("old-password");
    }

    private HikariDataSource rotatingPool() {
        HikariConfig config = new HikariConfig();
        config.setDataSource(new RotatingSecretDataSource(url, SECRET, secrets));
        config.setMaximumPoolSize(1);
        return new HikariDataSource(config);
    }

    private void rotatePassword(String password) throws SQLException {
        execute("ALTER USER app SET PASSWORD '" + password + "'");
        aws.putDbSecret(SECRET, "app", password);
    }

    private void retireConnections(HikariDataSource pool) {
        pool.getHikariPoolMXBean().softEvictConnections();
    }

    private void query(HikariDataSource pool) throws SQLException {
        try (Connection connection = pool.getConnection(); var statement = connection.createStatement()) {
            statement.execute("SELECT 1");
        }
    }

    private void execute(String sql) throws SQLException {
        try (var statement = admin.createStatement()) {
            statement.execute(sql);
        }
    }
}
