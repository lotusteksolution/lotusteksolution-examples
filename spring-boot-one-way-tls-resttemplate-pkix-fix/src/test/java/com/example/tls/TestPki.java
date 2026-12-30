package com.example.tls;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import javax.net.ssl.SSLContext;

import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import io.netty.pkitesting.CertificateBuilder;
import io.netty.pkitesting.X509Bundle;

/** Throwaway certificates and a tiny HTTPS server, created fresh on every test run. */
final class TestPki {

    private TestPki() {
    }

    static X509Bundle newCa(String name) throws Exception {
        return new CertificateBuilder()
                .subject("CN=" + name)
                .setIsCertificateAuthority(true)
                .buildSelfSigned();
    }

    static X509Bundle newServerCertificate(X509Bundle ca, String hostname) throws Exception {
        return new CertificateBuilder()
                .subject("CN=" + hostname)
                .addSanDnsName(hostname)
                .buildIssuedBy(ca);
    }

    static HttpsServer startServer(X509Bundle certificate) throws Exception {
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(certificate.toKeyManagerFactory().getKeyManagers(), null, null);

        HttpsServer server = HttpsServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setHttpsConfigurator(new HttpsConfigurator(sslContext));
        server.createContext("/status", exchange -> {
            byte[] body = "partner is up".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        return server;
    }

    static String url(HttpsServer server) throws IOException {
        return "https://localhost:" + server.getAddress().getPort();
    }
}
