package com.lotustek.openmodels;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OpenModelsApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenModelsApplication.class, args);
    }
}
