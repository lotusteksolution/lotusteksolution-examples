package com.example.demo;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.tools.ToolProvider;

import org.springframework.util.FileSystemUtils;

/**
 * Starts the demo app in its own JVM from a private copy of target/classes,
 * the way an IDE does, so a test can "edit" the code while the app runs.
 */
class RunningApp implements AutoCloseable {

    private static final Path BUILD_OUTPUT = Path.of("target/classes").toAbsolutePath();

    private final HttpClient http = HttpClient.newHttpClient();
    private final Path classes;
    private final Path log;
    private final int port;
    private final Process process;

    RunningApp(Path workDir, String... options) throws IOException {
        classes = workDir.resolve("classes");
        log = workDir.resolve("app.log");
        port = freePort();
        FileSystemUtils.copyRecursively(BUILD_OUTPUT, classes);

        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(List.of(options));
        command.addAll(List.of("-Dserver.port=" + port, "-cp", classpath(), "com.example.demo.DemoApplication"));
        process = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .redirectOutput(log.toFile())
                .start();
        waitUntil("the app to start", () -> statusOf("/hello") == 200);
    }

    /** Compiles a changed copy of a source file into the running app's classpath, like an IDE build. */
    void editJava(String fileName, String oldText, String newText) throws IOException {
        Path original = Path.of("src/main/java/com/example/demo", fileName);
        Path edited = Files.createDirectories(classes.resolveSibling("edited")).resolve(fileName);
        Files.writeString(edited, Files.readString(original).replace(oldText, newText));
        int result = ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "-parameters", "-cp", classpath(), "-d", classes.toString(), edited.toString());
        if (result != 0) {
            throw new IllegalStateException("Could not compile " + fileName);
        }
    }

    void editResource(String name, String oldText, String newText) throws IOException {
        Path file = classes.resolve(name);
        Files.writeString(file, Files.readString(file).replace(oldText, newText));
    }

    void writeResource(String name, String text) throws IOException {
        Files.writeString(classes.resolve(name), text);
    }

    HttpResponse<String> get(String path) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                    .header("Accept", "application/json, text/html, */*")
                    .timeout(Duration.ofSeconds(5))
                    .build();
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            return null; // not up yet, or in the middle of a restart
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    String body(String path) {
        HttpResponse<String> response = get(path);
        return response == null ? "" : response.body();
    }

    int statusOf(String path) {
        HttpResponse<String> response = get(path);
        return response == null ? 0 : response.statusCode();
    }

    String log() throws IOException {
        return Files.readString(log);
    }

    void waitUntil(String what, BooleanSupplier condition) throws IOException {
        long deadline = System.nanoTime() + Duration.ofSeconds(40).toNanos();
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() > deadline || !process.isAlive()) {
                throw new AssertionError("Gave up waiting for " + what + "\n" + log());
            }
            pause(Duration.ofMillis(100));
        }
    }

    static void pause(Duration time) {
        try {
            Thread.sleep(time.toMillis());
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The test classpath, with target/classes swapped for the private copy and test classes left out. */
    private String classpath() {
        String libraries = Arrays.stream(System.getProperty("java.class.path").split(File.pathSeparator))
                .filter(entry -> entry.endsWith(".jar"))
                .collect(Collectors.joining(File.pathSeparator));
        return Stream.of(classes.toString(), libraries).collect(Collectors.joining(File.pathSeparator));
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    @Override
    public void close() {
        process.destroy();
        process.onExit().join();
    }
}
