package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.skyscreamer.jsonassert.JSONAssert;

class LambdaJarIT {

    private static final long DIRECT_UPLOAD_LIMIT = 50_000_000;

    @Test
    void packagedJarHandlesAnSqsEvent(@TempDir Path temp) throws Exception {
        List<String> writes = new CopyOnWriteArrayList<>();
        HttpServer dynamo = startFakeDynamo(writes);
        Path response = temp.resolve("response.json");
        String jar = System.getProperty("lambda.jar");

        ProcessBuilder lambda = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", jar + File.pathSeparator + "target/test-classes",
                "com.example.orders.LambdaJarRunner",
                "src/test/resources/sqs-event.json",
                response.toString());
        lambda.environment().putAll(Map.of(
                "AWS_ENDPOINT_URL_DYNAMODB", "http://127.0.0.1:" + dynamo.getAddress().getPort(),
                "AWS_REGION", "us-east-1",
                "AWS_ACCESS_KEY_ID", "test",
                "AWS_SECRET_ACCESS_KEY", "test",
                "ORDERS_TABLE", "orders-from-env"));
        Process process = lambda.redirectErrorStream(true)
                .redirectOutput(new File("target/lambda-jar.log"))
                .start();

        try {
            assertThat(process.waitFor(60, TimeUnit.SECONDS)).isTrue();
            assertThat(process.exitValue()).isZero();
        } finally {
            process.destroyForcibly();
            dynamo.stop(0);
        }
        JSONAssert.assertEquals("""
                {"batchItemFailures":[{"itemIdentifier":"msg-2"}]}""", Files.readString(response), true);
        assertThat(writes).hasSize(2).allMatch(write -> write.contains("orders-from-env"));
        assertThat(Files.size(Path.of(jar))).isLessThan(DIRECT_UPLOAD_LIMIT);
    }

    /** Accepts every PutItem call and remembers its JSON. */
    private static HttpServer startFakeDynamo(List<String> writes) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            writes.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = "{}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/x-amz-json-1.0");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        return server;
    }
}
