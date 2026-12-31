package com.example.mtls;

import java.nio.file.Files;
import java.nio.file.Path;

import io.netty.pkitesting.X509Bundle;

/** Writes a throwaway CA, server certificate and client certificate for local use only. */
public class LocalCertificates {

    public static void main(String[] args) throws Exception {
        writeTo(Files.createDirectories(Path.of("certs")));
    }

    static X509Bundle writeTo(Path dir) throws Exception {
        X509Bundle ca = TestPki.newCa("Local Test CA");
        TestPki.write(dir, "ca", ca);
        TestPki.write(dir, "server", TestPki.newServerCertificate(ca));
        TestPki.write(dir, "client", TestPki.newClientCertificate(ca, "orders-service"));
        return ca;
    }
}
