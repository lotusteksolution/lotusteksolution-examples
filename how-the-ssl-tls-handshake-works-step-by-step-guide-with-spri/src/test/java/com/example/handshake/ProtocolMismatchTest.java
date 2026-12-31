package com.example.handshake;

import java.nio.file.Path;

import com.example.handshake.HandshakeProbe.Result;
import com.example.handshake.HandshakeProbe.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.ssl.pem.PemSslStoreDetails;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class ProtocolMismatchTest {

    @Test
    void tls12ClientIsRefusedByTls13OnlyServer(@TempDir Path certs) throws Exception {
        LocalCertificates.writeAll(certs);
        String server = "--spring.ssl.bundle.pem.server.";
        String client = "--spring.ssl.bundle.pem.client.";
        String ca = "file:" + certs.resolve("ca.crt");

        try (ConfigurableApplicationContext app = SpringApplication.run(HandshakeApplication.class,
                "--server.port=0",
                server + "options.enabled-protocols=TLSv1.3",
                server + "keystore.certificate=file:" + certs.resolve("server.crt"),
                server + "keystore.private-key=file:" + certs.resolve("server.key"),
                server + "truststore.certificate=" + ca,
                client + "keystore.certificate=file:" + certs.resolve("client.crt"),
                client + "keystore.private-key=file:" + certs.resolve("client.key"),
                client + "truststore.certificate=" + ca)) {
            int port = ((WebServerApplicationContext) app).getWebServer().getPort();

            Result result = HandshakeProbe.probe(
                    HandshakeDemo.context(null, PemSslStoreDetails.forCertificate(ca)),
                    "localhost", port, "TLSv1.2");

            assertThat(result.stage()).isEqualTo(Stage.HANDSHAKE_FAILED);
            assertThat(result.detail()).isEqualTo("Received fatal alert: protocol_version");
        }
    }
}
