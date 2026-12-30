package com.example.saml;

import org.springframework.boot.SpringApplication;

/** Runs the real app against the dev IdP: mvn spring-boot:test-run */
public class DevApplication {

    public static void main(String[] args) {
        DevIdp idp = DevIdp.start(0);
        System.setProperty("SAML_IDP_METADATA_URI", idp.metadataUri());
        SpringApplication.from(SamlReactApplication::main).run(args);
    }
}
