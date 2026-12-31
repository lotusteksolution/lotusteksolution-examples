package com.example.lambdavar;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

/** Runs the real compiler on a few class members and returns what it says. */
final class Javac {

    private Javac() {
    }

    /** The compiler's messages; an empty list means the code compiled. */
    static List<String> compile(int release, String members) throws IOException {
        return compile(release, members, Files.createTempDirectory("snippet"), List.of("-proc:none"));
    }

    /** Compiles the members with Lombok switched on and loads the resulting class. */
    static Class<?> loadWithLombok(String members) throws Exception {
        Path dir = Files.createTempDirectory("snippet");
        List<String> messages = compile(17, members, dir,
                List.of("-processor", "lombok.launch.AnnotationProcessorHider$AnnotationProcessor"));
        if (!messages.isEmpty()) {
            throw new IllegalStateException(messages.toString());
        }
        return new URLClassLoader(new URL[] {dir.toUri().toURL()}).loadClass("Snippet");
    }

    private static List<String> compile(int release, String members, Path dir, List<String> extraOptions)
            throws IOException {
        Path file = Files.writeString(dir.resolve("Snippet.java"), """
                import java.util.*;
                import java.util.function.*;
                import org.jspecify.annotations.NonNull;

                public class Snippet {
                    %s
                }
                """.formatted(members));

        var compiler = ToolProvider.getSystemJavaCompiler();
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        var options = new ArrayList<>(List.of(
                "--release", String.valueOf(release),
                "-classpath", System.getProperty("java.class.path"),
                "-d", dir.toString()));
        options.addAll(extraOptions);

        try (var files = compiler.getStandardFileManager(diagnostics, Locale.ENGLISH, null)) {
            compiler.getTask(null, files, diagnostics, options, null, files.getJavaFileObjects(file)).call();
        }
        return diagnostics.getDiagnostics().stream()
                .map(d -> d.getMessage(Locale.ENGLISH))
                .toList();
    }
}
