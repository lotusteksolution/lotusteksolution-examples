package com.example.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration
class HttpClientConfig {

    // Spring Boot's builder adds the trace header to every call
    @Bean
    RestClient stockClient(RestClient.Builder builder, @Value("${stock.url}") String url) {
        return builder.baseUrl(url).build();
    }

    // Still on RestTemplate? Its builder is traced too
    @Bean
    RestTemplate tracedRestTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    // The old Sleuth-era bean: it compiles, it works, and it cuts the trace in two
    @Bean
    RestTemplate untracedRestTemplate() {
        return new RestTemplate();
    }
}
