package com.example.handshake;

import org.springframework.boot.restclient.autoconfigure.RestClientSsl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HandshakeClientConfig {

    @Bean
    public RestClient tlsRestClient(RestClient.Builder builder, RestClientSsl ssl) {
        return builder.apply(ssl.fromBundle("client")).build();
    }
}
