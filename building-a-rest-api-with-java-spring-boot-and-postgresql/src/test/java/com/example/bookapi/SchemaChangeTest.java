package com.example.bookapi;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Last month's table has one row and no language column. Now deploy the new code. */
class SchemaChangeTest {

    EmbeddedPostgres postgres;

    @BeforeEach
    void lastMonthsDatabase() throws Exception {
        postgres = EmbeddedPostgres.start();
        Flyway.configure().dataSource(postgres.getPostgresDatabase()).target("1").load().migrate();
        try (Connection connection = postgres.getPostgresDatabase().getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    insert into books (title, author, isbn)
                    values ('Clean Code', 'Robert C. Martin', '9780132350884')
                    """);
        }
    }

    @AfterEach
    void stop() throws Exception {
        postgres.close();
    }

    @Test
    void updateStartsFineThenEveryRequestFails() throws Exception {
        try (var app = deploy("--spring.jpa.hibernate.ddl-auto=update", "--spring.flyway.enabled=false")) {
            assertThat(app.isRunning()).isTrue();
            assertThat(getBooks(app).statusCode()).isEqualTo(500);
        }
    }

    @Test
    void validateRefusesToStart() {
        assertThatThrownBy(() -> deploy("--spring.flyway.enabled=false"))
                .hasStackTraceContaining("missing column [language] in table [books]");
    }

    @Test
    void flywayMigratesTheOldRow() throws Exception {
        try (var app = deploy()) {
            HttpResponse<String> response = getBooks(app);
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains("\"title\":\"Clean Code\"", "\"language\":\"en\"");
        }
    }

    private ConfigurableApplicationContext deploy(String... extra) {
        List<String> args = new ArrayList<>(List.of(extra));
        args.add("--server.port=0");
        args.add("--spring.datasource.url=" + postgres.getJdbcUrl("postgres", "postgres"));
        args.add("--spring.datasource.username=postgres");
        args.add("--spring.datasource.password=postgres");
        return new SpringApplicationBuilder(BookApiApplication.class).run(args.toArray(String[]::new));
    }

    private HttpResponse<String> getBooks(ConfigurableApplicationContext app) throws Exception {
        String port = app.getEnvironment().getProperty("local.server.port");
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/books")).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
