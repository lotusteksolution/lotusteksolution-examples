package com.example.tls;

import java.time.Duration;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration
public class PartnerTlsConfig {

    @Bean
    public ClientHttpRequestFactory partnerRequestFactory(SslBundles sslBundles) {
        SslBundle partner = sslBundles.getBundle("partner");
        HttpClientSettings settings = HttpClientSettings.ofSslBundle(partner)
                .withConnectTimeout(Duration.ofSeconds(2))
                .withReadTimeout(Duration.ofSeconds(5));
        return ClientHttpRequestFactoryBuilder.detect().build(settings);
    }

    @Bean
    @SuppressWarnings("removal") // RestTemplate is deprecated since Spring Framework 7.1
    public RestTemplate partnerRestTemplate(ClientHttpRequestFactory partnerRequestFactory) {
        return new RestTemplate(partnerRequestFactory);
    }

    @Bean
    public RestClient partnerRestClient(RestClient.Builder builder,
            ClientHttpRequestFactory partnerRequestFactory) {
        return builder.requestFactory(partnerRequestFactory).build();
    }
}
