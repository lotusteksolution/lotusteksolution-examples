package com.example.handshake;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import com.example.handshake.HandshakeProbe.Result;
import com.example.handshake.HandshakeProbe.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ssl.pem.PemSslStoreDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HandshakeTest {

    @TempDir
    static Path certs;

    @LocalServerPort
    int port;

    @Autowired
    RestClient tlsRestClient;

    @BeforeAll
    static void createCertificates() throws Exception {
        LocalCertificates.writeAll(certs);
    }

    @DynamicPropertySource
    static void useTestCertificates(DynamicPropertyRegistry registry) {
        for (String side : new String[] {"server", "client"}) {
            String bundle = "spring.ssl.bundle.pem." + side + ".";
            registry.add(bundle + "keystore.certificate", () -> file(side + ".crt"));
            registry.add(bundle + "keystore.private-key", () -> file(side + ".key"));
            registry.add(bundle + "truststore.certificate", () -> file("ca.crt"));
        }
    }

    @Test
    void restClientNegotiatesTls13AndSendsItsCertificate() {
        String seenByServer = tlsRestClient.get()
                .uri("https://localhost:" + port + "/handshake")
                .retrieve().body(String.class);

        assertThat(seenByServer).startsWith("TLSv1.3 TLS_AES_").endsWith("CN=orders-service");
    }

    @Test
    void tls12NeedsTwoRoundTripsAndShowsTheCertificates() throws Exception {
        try (WireRecorder wire = new WireRecorder(port)) {
            List<String> flights = recordHandshake(wire, "TLSv1.2");

            assertThat(flights).hasSize(4); // client, server, client, server
            assertThat(flights.get(1)).contains("Certificate", "ServerHelloDone");
            assertThat(wire.sawInClearText("orders-service")).isTrue();
        }
    }

    @Test
    void tls13NeedsOneRoundTripAndHidesTheCertificates() throws Exception {
        try (WireRecorder wire = new WireRecorder(port)) {
            List<String> flights = recordHandshake(wire, "TLSv1.3");

            // The client is done after one answer from the server. Its own last flight may still be on its way.
            assertThat(flights).hasSizeBetween(2, 3);
            assertThat(flights.get(0)).isEqualTo("client: ClientHello");
            assertThat(flights.get(1)).startsWith("server: ServerHello").doesNotContain("Certificate");
            assertThat(wire.sawInClearText("orders-service")).isFalse();
        }
    }

    @Test
    void tls12ReportsMissingClientCertificateDuringTheHandshake() throws Exception {
        Result result = HandshakeProbe.probe(withoutCertificate(), "localhost", port, "TLSv1.2");

        assertThat(result.stage()).isEqualTo(Stage.HANDSHAKE_FAILED);
    }

    @RepeatedTest(20) // repeated to show it isn't a lucky timing
    void tls13ReportsMissingClientCertificateAfterTheHandshake() throws Exception {
        Result result = HandshakeProbe.probe(withoutCertificate(), "localhost", port, "TLSv1.3");

        assertThat(result.stage()).isEqualTo(Stage.FAILED_AFTER_HANDSHAKE);
    }

    @Test
    void plainSslSocketAcceptsTheWrongHostName() throws Exception {
        // The certificate is for "localhost", not for 127.0.0.1
        try (SSLSocket socket = (SSLSocket) withCertificate().getSocketFactory()
                .createSocket("127.0.0.1", port)) {
            socket.startHandshake(); // no exception
        }

        Result result = HandshakeProbe.probe(withCertificate(), "127.0.0.1", port);
        assertThat(result.stage()).isEqualTo(Stage.HANDSHAKE_FAILED);
        assertThat(result.detail()).contains("No subject alternative names matching IP address 127.0.0.1");
    }

    @Test
    void unknownCaFailsWithPkixError() throws Exception {
        String otherCa = LocalCertificates.newCa("Other CA").getCertificatePEM();
        SSLContext context = HandshakeDemo.context(null, PemSslStoreDetails.forCertificate(otherCa));

        Result result = HandshakeProbe.probe(context, "localhost", port);

        assertThat(result.stage()).isEqualTo(Stage.HANDSHAKE_FAILED);
        assertThat(result.detail()).contains("PKIX path building failed");
    }

    /** Returns what was on the wire when startHandshake() returned. */
    private static List<String> recordHandshake(WireRecorder wire, String protocol) throws IOException {
        try (SSLSocket socket = (SSLSocket) withCertificate().getSocketFactory()
                .createSocket("localhost", wire.port())) {
            socket.setEnabledProtocols(new String[] {protocol});
            socket.startHandshake();
            return wire.flights();
        }
    }

    private static SSLContext withCertificate() {
        return HandshakeDemo.context(PemSslStoreDetails.forCertificate(file("client.crt"))
                .withPrivateKey(file("client.key")), PemSslStoreDetails.forCertificate(file("ca.crt")));
    }

    private static SSLContext withoutCertificate() {
        return HandshakeDemo.context(null, PemSslStoreDetails.forCertificate(file("ca.crt")));
    }

    private static String file(String name) {
        return "file:" + certs.resolve(name);
    }
}
