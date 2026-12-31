package com.example.partner;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** A stand-in for the partner's API. It reads partner.yml, not application.yml. */
@SpringBootApplication
public class PartnerApplication {

    public static void main(String[] args) {
        builder().run(args);
    }

    public static SpringApplicationBuilder builder() {
        return new SpringApplicationBuilder(PartnerApplication.class)
                .properties("spring.config.name=partner");
    }
}
