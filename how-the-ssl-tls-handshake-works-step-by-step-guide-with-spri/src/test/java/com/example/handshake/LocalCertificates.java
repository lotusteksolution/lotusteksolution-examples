package com.example.handshake;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.netty.pkitesting.CertificateBuilder;
import io.netty.pkitesting.CertificateBuilder.ExtendedKeyUsage;
import io.netty.pkitesting.X509Bundle;

/** Creates a throwaway CA, server and client certificate. For local use only. */
public final class LocalCertificates {

    private LocalCertificates() {
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createDirectories(Path.of("certs"));
        writeAll(dir);
        System.out.println("Wrote certificates to " + dir.toAbsolutePath());
    }

    static void writeAll(Path dir) throws Exception {
        X509Bundle ca = newCa("Demo CA");
        write(dir, "ca", ca);
        write(dir, "server", new CertificateBuilder()
                .subject("CN=localhost")
                .addSanDnsName("localhost")
                .addExtendedKeyUsage(ExtendedKeyUsage.PKIX_KP_SERVER_AUTH)
                .buildIssuedBy(ca));
        write(dir, "client", new CertificateBuilder()
                .subject("CN=orders-service")
                .addExtendedKeyUsage(ExtendedKeyUsage.PKIX_KP_CLIENT_AUTH)
                .buildIssuedBy(ca));
    }

    static X509Bundle newCa(String name) throws Exception {
        return new CertificateBuilder()
                .subject("CN=" + name)
                .setIsCertificateAuthority(true)
                .buildSelfSigned();
    }

    private static void write(Path dir, String name, X509Bundle bundle) throws IOException {
        Files.writeString(dir.resolve(name + ".crt"), bundle.getCertificatePEM());
        Files.writeString(dir.resolve(name + ".key"), bundle.getPrivateKeyPEM());
    }
}
