package com.lotusteksolution.orders.after;

import com.lotusteksolution.orders.ClientNameInterceptor;

import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class HttpConfig {

    @Bean
    RestClientCustomizer clientNameCustomizer() {
        return builder -> builder.requestInterceptor(new ClientNameInterceptor());
    }
}
