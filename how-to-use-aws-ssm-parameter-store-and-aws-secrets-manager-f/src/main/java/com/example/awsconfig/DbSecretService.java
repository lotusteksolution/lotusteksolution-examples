package com.example.awsconfig;

import java.time.Duration;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.github.benmanes.caffeine.cache.Ticker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class DbSecretService {

    private final SecretsManagerClient secretsManager;
    private final JsonMapper json;
    private final LoadingCache<String, DbCredentials> cache;

    public DbSecretService(SecretsManagerClient secretsManager, JsonMapper json, Ticker ticker,
            @Value("${app.secrets.ttl}") Duration ttl) {
        this.secretsManager = secretsManager;
        this.json = json;
        this.cache = Caffeine.newBuilder()
                .ticker(ticker)
                .expireAfterWrite(ttl)
                .build(this::fetch);
    }

    public DbCredentials get(String secretId) {
        return cache.get(secretId);
    }

    /**
     * Call this when the database rejected {@code rejected}. If another thread already
     * loaded newer credentials, they are returned without a second AWS call.
     */
    public DbCredentials refresh(String secretId, DbCredentials rejected) {
        return cache.asMap().compute(secretId, (id, current) ->
                current != null && !current.equals(rejected) ? current : fetch(id));
    }

    private DbCredentials fetch(String secretId) {
        String secret = secretsManager.getSecretValue(r -> r.secretId(secretId)).secretString();
        return json.readValue(secret, DbCredentials.class);
    }
}
