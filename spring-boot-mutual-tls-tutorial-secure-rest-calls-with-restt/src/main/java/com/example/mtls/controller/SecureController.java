package com.example.mtls.controller;

import com.example.mtls.service.SecureApiClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecureController {

    private final SecureApiClient apiClient;

    public SecureController(SecureApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping("/test-mtls")
    public String testMtls() {
        return apiClient.callSecureEndpoint();
    }
}
