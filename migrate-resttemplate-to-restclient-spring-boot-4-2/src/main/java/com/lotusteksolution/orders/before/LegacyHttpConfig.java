package com.lotusteksolution.orders.before;

import com.lotusteksolution.orders.ClientNameInterceptor;

import org.springframework.boot.restclient.RestTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class LegacyHttpConfig {

    @Bean
    RestTemplateCustomizer clientNameTemplateCustomizer() {
        return restTemplate -> restTemplate.getInterceptors().add(new ClientNameInterceptor());
    }
}
