package com.example.handshake;

import java.security.cert.X509Certificate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HandshakeController {

    /** Tells the caller what the server saw during the handshake. */
    @GetMapping("/handshake")
    public String handshake(
            @RequestAttribute("jakarta.servlet.request.secure_protocol") String protocol,
            @RequestAttribute("jakarta.servlet.request.cipher_suite") String cipher,
            @RequestAttribute("jakarta.servlet.request.X509Certificate") X509Certificate[] client) {
        return protocol + " " + cipher + " " + client[0].getSubjectX500Principal().getName();
    }
}
