package com.example.partner;

import java.security.cert.X509Certificate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PartnerController {

    @GetMapping("/secure-endpoint")
    public String secureEndpoint(
            @RequestAttribute("jakarta.servlet.request.X509Certificate") X509Certificate[] chain) {
        return "Hello, " + chain[0].getSubjectX500Principal().getName();
    }
}
