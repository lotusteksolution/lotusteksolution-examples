package com.example.awsconfig;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSourceConfig {

    @Bean
    HikariDataSource dataSource(DbSecretService secrets,
            @Value("${app.db.url}") String url,
            @Value("${app.db.secret-id}") String secretId) {
        HikariConfig config = new HikariConfig();
        // No username or password here: Hikari asks our DataSource for each new connection
        config.setDataSource(new RotatingSecretDataSource(url, secretId, secrets));
        return new HikariDataSource(config);
    }
}
