package com.example.handshake;

import javax.net.ssl.SSLContext;

import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.pem.PemSslStoreBundle;
import org.springframework.boot.ssl.pem.PemSslStoreDetails;

/** Run this while HandshakeApplication is running on port 8443. */
public final class HandshakeDemo {

    private HandshakeDemo() {
    }

    public static void main(String[] args) throws Exception {
        PemSslStoreDetails ca = PemSslStoreDetails.forCertificate("file:certs/ca.crt");
        PemSslStoreDetails client = PemSslStoreDetails.forCertificate("file:certs/client.crt")
                .withPrivateKey("file:certs/client.key");

        for (String protocol : new String[] {"TLSv1.2", "TLSv1.3"}) {
            run(protocol + ", with client certificate", context(client, ca), protocol);
            run(protocol + ", no client certificate", context(null, ca), protocol);
        }
    }

    static SSLContext context(PemSslStoreDetails keystore, PemSslStoreDetails truststore) {
        return SslBundle.of(new PemSslStoreBundle(keystore, truststore)).createSslContext();
    }

    private static void run(String title, SSLContext context, String protocol) throws Exception {
        try (WireRecorder wire = new WireRecorder(8443)) {
            HandshakeProbe.Result result =
                    HandshakeProbe.probe(context, "localhost", wire.port(), protocol);
            System.out.println("== " + title);
            wire.flights().forEach(flight -> System.out.println("  " + flight));
            System.out.println("  => " + result.stage() + ": " + result.detail());
        }
    }
}
