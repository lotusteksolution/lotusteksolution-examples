package com.example.mtls.config;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpRequestFactory;

/** Opens connections with an SSL bundle, and switches to the new certificate when the bundle reloads. */
public class ReloadingRequestFactory implements ClientHttpRequestFactory {

    private volatile ClientHttpRequestFactory current;

    public ReloadingRequestFactory(SslBundles sslBundles, String bundleName) {
        this.current = build(sslBundles.getBundle(bundleName));
        sslBundles.addBundleUpdateHandler(bundleName, updated -> this.current = build(updated));
    }

    @Override
    public ClientHttpRequest createRequest(URI uri, HttpMethod method) throws IOException {
        return current.createRequest(uri, method);
    }

    static ClientHttpRequestFactory build(SslBundle bundle) {
        HttpClientSettings settings = HttpClientSettings.ofSslBundle(bundle)
                .withConnectTimeout(Duration.ofSeconds(2))
                .withReadTimeout(Duration.ofSeconds(5));
        return ClientHttpRequestFactoryBuilder.detect().build(settings);
    }
}
