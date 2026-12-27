package com.lotustek.openmodels;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OpenModelConfig {

    @Bean
    OpenModelClient openModelClient(OpenModelProperties props) {
        return new OpenModelClient(RestClient.builder(), props);
    }
}
