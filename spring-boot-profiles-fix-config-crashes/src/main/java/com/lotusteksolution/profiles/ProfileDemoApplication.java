package com.lotusteksolution.profiles;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ProfileDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProfileDemoApplication.class, args);
    }

    public static SpringApplication withAdditionalProfiles(String... profiles) {
        SpringApplication app = new SpringApplication(ProfileDemoApplication.class);
        app.setAdditionalProfiles(profiles);
        return app;
    }
}
