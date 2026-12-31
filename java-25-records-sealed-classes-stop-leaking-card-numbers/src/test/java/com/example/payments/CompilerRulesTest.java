package com.example.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the real javac on small sources to prove what it rejects and what it lets through. */
class CompilerRulesTest {

    @TempDir
    Path outputDir;

    // GiftCard is the new payment type somebody just added.
    private static final String METHODS = """
            sealed interface Method permits Card, PayPal, GiftCard {}
            record Card(String number) implements Method {}
            record PayPal(String email) implements Method {}
            record GiftCard(String code) implements Method {}
            """;

    @Test
    void withoutDefaultTheForgottenTypeDoesNotCompile() {
        var errors = compile("25", new Source("Fees", METHODS + """
                class Fees {
                    static int percent(Method method) {
                        return switch (method) {
                            case Card _ -> 3;
                            case PayPal _ -> 4;
                        };
                    }
                }
                """));

        assertEquals(List.of("the switch expression does not cover all possible input values"),
                errors);
    }

    @Test
    void withDefaultTheForgottenTypeCompilesWithoutAWord() {
        var errors = compile("25", new Source("Fees", METHODS + """
                class Fees {
                    static int percent(Method method) {
                        return switch (method) {
                            case Card _ -> 3;
                            default -> 4;
                        };
                    }
                }
                """));

        assertEquals(List.of(), errors);
    }

    @Test
    void permittedTypesCannotLiveInAnotherPackageWithoutAModule() {
        var errors = compile("25",
                new Source("api/Method", """
                        package api;
                        public sealed interface Method permits impl.Card {}
                        """),
                new Source("impl/Card", """
                        package impl;
                        public record Card(String number) implements api.Method {}
                        """));

        assertTrue(errors.toString().contains("in unnamed module cannot extend a sealed class"
                + " in a different package"), errors.toString());
    }

    @Test
    void codeBeforeThisNeedsJava25() {
        var source = new Source("Expiry", """
                record Expiry(int month, int year) {
                    Expiry(String text) {
                        var parts = text.split("/");
                        this(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                    }
                }
                """);

        assertEquals(List.of(), compile("25", source));
        var errors = compile("24", source);
        assertEquals(1, errors.size());
        assertTrue(errors.getFirst().startsWith(
                "flexible constructors is not supported in -source 24"), errors.getFirst());
    }

    private List<String> compile(String release, Source... sources) {
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        var options = List.of("--release", release, "-proc:none", "-d", outputDir.toString());
        ToolProvider.getSystemJavaCompiler()
                .getTask(null, null, diagnostics, options, null, List.of(sources))
                .call();
        return diagnostics.getDiagnostics().stream()
                .filter(d -> d.getKind() == javax.tools.Diagnostic.Kind.ERROR)
                .flatMap(d -> Stream.of(d.getMessage(Locale.ENGLISH)))
                .toList();
    }

    private static final class Source extends SimpleJavaFileObject {
        private final String code;

        Source(String path, String code) {
            super(URI.create("string:///" + path + ".java"), Kind.SOURCE);
            this.code = code;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return code;
        }
    }
}
