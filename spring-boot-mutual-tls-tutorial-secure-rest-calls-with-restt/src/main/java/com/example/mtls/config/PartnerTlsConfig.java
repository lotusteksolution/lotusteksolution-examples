package com.example.mtls.config;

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
        return new ReloadingRequestFactory(sslBundles, "partner");
    }

    @Bean
    @SuppressWarnings("removal") // RestTemplate is deprecated since Spring Framework 7.1
    public RestTemplate mtlsRestTemplate(ClientHttpRequestFactory partnerRequestFactory) {
        return new RestTemplate(partnerRequestFactory);
    }

    @Bean
    public RestClient mtlsRestClient(RestClient.Builder builder,
            ClientHttpRequestFactory partnerRequestFactory) {
        return builder.requestFactory(partnerRequestFactory).build();
    }
}
