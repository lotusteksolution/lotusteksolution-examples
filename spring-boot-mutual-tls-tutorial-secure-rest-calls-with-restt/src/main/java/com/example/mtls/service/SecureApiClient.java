package com.example.mtls.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@SuppressWarnings("removal")
public class SecureApiClient {

    private final RestTemplate restTemplate;
    private final String secureApiUrl;

    public SecureApiClient(RestTemplate mtlsRestTemplate,
            @Value("${external.secure-api-url}") String secureApiUrl) {
        this.restTemplate = mtlsRestTemplate;
        this.secureApiUrl = secureApiUrl;
    }

    public String callSecureEndpoint() {
        return restTemplate.getForObject(secureApiUrl, String.class);
    }
}
