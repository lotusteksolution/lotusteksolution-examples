package com.example.orders;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.cloud.function.adapter.aws.FunctionInvoker;

/** Started by LambdaJarIT in its own JVM, with the packaged jar on the classpath. */
public class LambdaJarRunner {

    public static void main(String[] args) throws Exception {
        try (InputStream event = Files.newInputStream(Path.of(args[0]));
                OutputStream response = Files.newOutputStream(Path.of(args[1]))) {
            new FunctionInvoker().handleRequest(event, response, null);
        }
        System.exit(0);
    }
}
