package com.example.handshake;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

/** Opens one TLS connection and reports how far it got. */
public final class HandshakeProbe {

    public enum Stage { HANDSHAKE_FAILED, FAILED_AFTER_HANDSHAKE, OK }

    public record Result(Stage stage, String protocol, String cipher, String detail) {
    }

    private HandshakeProbe() {
    }

    public static Result probe(SSLContext context, String host, int port, String... protocols)
            throws IOException {
        try (SSLSocket socket = (SSLSocket) context.getSocketFactory().createSocket(host, port)) {
            socket.setSoTimeout(5_000);
            SSLParameters parameters = socket.getSSLParameters();
            parameters.setEndpointIdentificationAlgorithm("HTTPS"); // check the host name
            if (protocols.length > 0) {
                parameters.setProtocols(protocols);
            }
            socket.setSSLParameters(parameters);

            try {
                socket.startHandshake();
            } catch (IOException e) {
                return new Result(Stage.HANDSHAKE_FAILED, null, null, e.getMessage());
            }

            String protocol = socket.getSession().getProtocol();
            String cipher = socket.getSession().getCipherSuite();
            try {
                String status = requestStatusLine(socket, host);
                return new Result(Stage.OK, protocol, cipher, status);
            } catch (IOException e) {
                return new Result(Stage.FAILED_AFTER_HANDSHAKE, protocol, cipher, e.getMessage());
            }
        }
    }

    /** The server's verdict on our certificate only arrives when we read. */
    private static String requestStatusLine(SSLSocket socket, String host) throws IOException {
        String request = "GET /handshake HTTP/1.1\r\nHost: " + host + "\r\nConnection: close\r\n\r\n";
        socket.getOutputStream().write(request.getBytes(StandardCharsets.US_ASCII));
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
        String status = reader.readLine();
        if (status == null) {
            throw new IOException("Server closed the connection without an answer");
        }
        return status;
    }
}
