package com.example.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ClientConfig {

    // Old way: deprecated for removal, kept here only for the comparison
    @Bean
    @SuppressWarnings("removal")
    RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    // Blocking replacement for RestTemplate
    @Bean
    RestClient restClient(RestClient.Builder builder, @Value("${shop.api-url}") String apiUrl) {
        return builder.baseUrl(apiUrl).build();
    }

    // Non-blocking client
    @Bean
    WebClient webClient(WebClient.Builder builder, @Value("${shop.api-url}") String apiUrl) {
        return builder.baseUrl(apiUrl).build();
    }
}
