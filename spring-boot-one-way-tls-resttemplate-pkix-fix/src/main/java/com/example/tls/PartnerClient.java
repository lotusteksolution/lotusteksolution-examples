package com.example.tls;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@SuppressWarnings("removal")
public class PartnerClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PartnerClient(RestTemplate partnerRestTemplate,
            @Value("${partner.base-url}") String baseUrl) {
        this.restTemplate = partnerRestTemplate;
        this.baseUrl = baseUrl;
    }

    public String getStatus() {
        return restTemplate.getForObject(baseUrl + "/status", String.class);
    }
}
