package com.example.handshake;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Sits between a client and a TLS server on this machine, passes every byte on unchanged, and
 * writes down the TLS records it sees. It has no keys, so it sees what any network in between sees.
 */
public final class WireRecorder implements AutoCloseable {

    private static final Map<Integer, String> HANDSHAKE_MESSAGES = Map.of(
            1, "ClientHello", 2, "ServerHello", 4, "NewSessionTicket", 11, "Certificate",
            12, "ServerKeyExchange", 13, "CertificateRequest", 14, "ServerHelloDone",
            15, "CertificateVerify", 16, "ClientKeyExchange");

    private final ServerSocket listener;
    private final int targetPort;
    private final List<String> flights = new ArrayList<>();
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private String lastSender;

    public WireRecorder(int targetPort) throws IOException {
        this.targetPort = targetPort;
        this.listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        start(this::acceptOneClient);
    }

    public int port() {
        return listener.getLocalPort();
    }

    /** One line per flight: everything one side sent before the other side answered. */
    public synchronized List<String> flights() {
        return List.copyOf(flights);
    }

    public synchronized boolean sawInClearText(String text) {
        return bytes.toString(StandardCharsets.ISO_8859_1).contains(text);
    }

    private void acceptOneClient() throws IOException {
        Socket client = listener.accept();
        Socket server = new Socket(InetAddress.getLoopbackAddress(), targetPort);
        start(() -> forward("client", client, server));
        start(() -> forward("server", server, client));
    }

    private void forward(String sender, Socket from, Socket to) throws IOException {
        DataInputStream in = new DataInputStream(from.getInputStream());
        boolean encrypted = false;
        while (true) {
            byte[] header = in.readNBytes(5); // type (1 byte), version (2), length (2)
            if (header.length < 5) {
                to.shutdownOutput();
                return;
            }
            byte[] body = in.readNBytes((header[3] & 0xff) << 8 | header[4] & 0xff);
            record(sender, header, body, describe(header[0], body, encrypted));
            encrypted |= header[0] == 20;

            byte[] wholeRecord = new byte[header.length + body.length];
            System.arraycopy(header, 0, wholeRecord, 0, header.length);
            System.arraycopy(body, 0, wholeRecord, header.length, body.length);
            to.getOutputStream().write(wholeRecord);
        }
    }

    private static String describe(int type, byte[] body, boolean encrypted) {
        if (type == 20) {
            return "ChangeCipherSpec";
        }
        if (encrypted || type == 23) {
            return "[encrypted]";
        }
        if (type == 21) {
            return "Alert";
        }
        // One record can carry several handshake messages: type (1 byte), length (3), content
        List<String> names = new ArrayList<>();
        for (int i = 0; i + 4 <= body.length; ) {
            names.add(HANDSHAKE_MESSAGES.getOrDefault((int) body[i], "Unknown"));
            i += 4 + ((body[i + 1] & 0xff) << 16 | (body[i + 2] & 0xff) << 8 | body[i + 3] & 0xff);
        }
        return String.join(", ", names);
    }

    private synchronized void record(String sender, byte[] header, byte[] body, String what) {
        bytes.writeBytes(header);
        bytes.writeBytes(body);
        if (sender.equals(lastSender)) {
            int last = flights.size() - 1;
            flights.set(last, flights.get(last) + ", " + what);
        } else {
            flights.add(sender + ": " + what);
        }
        lastSender = sender;
    }

    private interface IoTask {
        void run() throws IOException;
    }

    private static void start(IoTask task) {
        Thread thread = new Thread(() -> {
            try {
                task.run();
            } catch (IOException e) {
                // A closed connection ends the recording
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void close() throws IOException {
        listener.close();
    }
}
