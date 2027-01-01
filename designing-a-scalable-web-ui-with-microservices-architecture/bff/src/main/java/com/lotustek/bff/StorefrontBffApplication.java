package com.lotustek.bff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DownstreamProperties.class)
public class StorefrontBffApplication {

    public static void main(String[] args) {
        SpringApplication.run(StorefrontBffApplication.class, args);
    }
}
