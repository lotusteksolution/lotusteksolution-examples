package com.lotustek.gateway;

import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.caffeine.Bucket4jCaffeine;
import io.github.bucket4j.distributed.proxy.AsyncProxyManager;
import java.net.InetSocketAddress;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.support.ipresolver.XForwardedRemoteAddressResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimiterConfig {

    private static final XForwardedRemoteAddressResolver TRUSTED_PROXY_RESOLVER =
            XForwardedRemoteAddressResolver.maxTrustedIndex(1);

    @Bean
    public AsyncProxyManager<String> caffeineProxyManager() {
        return Bucket4jCaffeine
                .<String>builderFor(Caffeine.newBuilder().maximumSize(10_000))
                .build()
                .asAsync();
    }

    @Bean
    @Primary
    public KeyResolver clientKeyResolver() {
        return exchange -> {
            String apiKey = exchange.getRequest().getHeaders().getFirst("X-Api-Key");
            if (apiKey != null && !apiKey.isBlank()) {
                return Mono.just("key:" + apiKey.trim());
            }
            InetSocketAddress remote = TRUSTED_PROXY_RESOLVER.resolve(exchange);
            if (remote != null && remote.getAddress() != null) {
                return Mono.just("ip:" + remote.getAddress().getHostAddress());
            }
            return Mono.empty();
        };
    }

    @Bean
    public KeyResolver strictApiKeyResolver() {
        return exchange -> {
            String apiKey = exchange.getRequest().getHeaders().getFirst("X-Api-Key");
            if (apiKey != null && !apiKey.isBlank()) {
                return Mono.just("key:" + apiKey.trim());
            }
            return Mono.empty();
        };
    }
}
