package com.example.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the real javac on small sources to prove what it accepts, rejects and misses. */
class CompilerChecksTest {

    private static final String TWO_METHODS = """
            public sealed interface Method {
                record Card(boolean corporate) implements Method {}
                record PayPal() implements Method {}
            }
            """;

    private static final String THREE_METHODS = """
            public sealed interface Method {
                record Card(boolean corporate) implements Method {}
                record PayPal() implements Method {}
                record Crypto() implements Method {}
            }
            """;

    private static final String NO_DEFAULT = """
            public class Fees {
                public static String fee(Method method) {
                    return switch (method) {
                        case Method.Card card -> "2.5%";
                        case Method.PayPal payPal -> "3.0%";
                    };
                }
            }
            """;

    private static final String WITH_DEFAULT = """
            public class Fees {
                public static String fee(Method method) {
                    return switch (method) {
                        case Method.Card card -> "2.5%";
                        default -> "3.0%";
                    };
                }
            }
            """;

    @TempDir
    Path dir;

    @Test
    void newTypeBreaksTheBuildWhenThereIsNoDefault() throws Exception {
        assertEquals("", compile("Method", TWO_METHODS, "Fees", NO_DEFAULT));

        String errors = compile("Method", THREE_METHODS, "Fees", NO_DEFAULT);
        assertTrue(errors.contains(
                "the switch expression does not cover all possible input values"), errors);
    }

    @Test
    void defaultHidesTheNewTypeAndChargesTheWrongFee() throws Exception {
        assertEquals("", compile("Method", THREE_METHODS, "Fees", WITH_DEFAULT));

        assertEquals("3.0%", feeFor("Method$Crypto"));
    }

    @Test
    void crash3_oldClassFileMeetsANewType() throws Exception {
        // Build 1: both files. Build 2: only the library changes, Fees.class stays old.
        assertEquals("", compile("Method", TWO_METHODS, "Fees", NO_DEFAULT));
        assertEquals("", compile("Method", THREE_METHODS));

        InvocationTargetException error = assertThrows(InvocationTargetException.class,
                () -> feeFor("Method$Crypto"));
        assertInstanceOf(MatchException.class, error.getCause());
    }

    @Test
    void generalCaseBeforeTheGuardedOneIsRejected() throws Exception {
        String errors = compile("Method", TWO_METHODS, "Fees", """
                public class Fees {
                    public static String fee(Method method) {
                        return switch (method) {
                            case Method.Card card -> "2.5%";
                            case Method.Card card when card.corporate() -> "1.5%";
                            case Method.PayPal payPal -> "3.0%";
                        };
                    }
                }
                """);

        assertTrue(errors.contains(
                "this case label is dominated by a preceding case label"), errors);
    }

    @Test
    void twoOppositeGuardsDoNotCoverTheType() throws Exception {
        String errors = compile("Method", TWO_METHODS, "Fees", """
                public class Fees {
                    public static String fee(Method method) {
                        return switch (method) {
                            case Method.Card card when card.corporate() -> "1.5%";
                            case Method.Card card when !card.corporate() -> "2.5%";
                            case Method.PayPal payPal -> "3.0%";
                        };
                    }
                }
                """);

        assertTrue(errors.contains(
                "the switch expression does not cover all possible input values"), errors);
    }

    /** Compiles name/source pairs into the temp folder and returns javac's messages. */
    private String compile(String... namesAndSources) throws IOException {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        List<Path> files = new ArrayList<>();
        for (int i = 0; i < namesAndSources.length; i += 2) {
            files.add(Files.writeString(
                    dir.resolve(namesAndSources[i] + ".java"), namesAndSources[i + 1]));
        }
        StringWriter messages = new StringWriter();
        try (var manager = javac.getStandardFileManager(null, Locale.ENGLISH, null)) {
            List<String> options = List.of(
                    "--release", "21", "-d", dir.toString(), "-cp", dir.toString());
            boolean ok = javac.getTask(messages, manager, null, options, null,
                    manager.getJavaFileObjectsFromPaths(files)).call();
            return ok ? "" : messages.toString();
        }
    }

    /** Loads the compiled classes and calls Fees.fee(...) with a new instance of the type. */
    private String feeFor(String typeName) throws Exception {
        try (var loader = new URLClassLoader(new URL[] {dir.toUri().toURL()})) {
            Object method = loader.loadClass(typeName).getDeclaredConstructor().newInstance();
            return (String) loader.loadClass("Fees")
                    .getMethod("fee", loader.loadClass("Method"))
                    .invoke(null, method);
        }
    }
}
