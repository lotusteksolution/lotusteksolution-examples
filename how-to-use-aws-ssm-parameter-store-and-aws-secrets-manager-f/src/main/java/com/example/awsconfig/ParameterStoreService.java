package com.example.awsconfig;

import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.github.benmanes.caffeine.cache.Ticker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.Parameter;

@Service
public class ParameterStoreService {

    private final SsmClient ssm;
    private final LoadingCache<String, String> cache;

    public ParameterStoreService(SsmClient ssm, Ticker ticker,
            @Value("${app.parameters.refresh-after}") Duration refreshAfter) {
        this.ssm = ssm;
        this.cache = Caffeine.newBuilder()
                .ticker(ticker)
                .maximumSize(1_000)
                .refreshAfterWrite(refreshAfter)
                .build(this::fetch);
    }

    /** One parameter, cached. If a refresh fails, callers keep the last good value. */
    public String get(String name) {
        return cache.get(name);
    }

    /** Every parameter under a path. The paginator follows nextToken for you. */
    public Map<String, String> getByPath(String path) {
        return ssm.getParametersByPathPaginator(r -> r.path(path).recursive(true).withDecryption(true))
                .stream()
                .flatMap(page -> page.parameters().stream())
                .collect(Collectors.toMap(Parameter::name, Parameter::value));
    }

    private String fetch(String name) {
        // withDecryption is ignored for String parameters, so always asking is safe
        return ssm.getParameter(r -> r.name(name).withDecryption(true)).parameter().value();
    }
}
