package com.lotusteksolution.typeannotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the real javac on small sources, with and without the Nullness Checker. */
class CompileTimeTest {

    private static final String NULL_IN_NON_NULL = """
            import java.util.ArrayList;
            import java.util.List;
            import org.jspecify.annotations.NonNull;

            class Demo {
                @NonNull String name = null;

                void add() {
                    List<@NonNull String> emails = new ArrayList<>();
                    emails.add(null);
                }
            }
            """;

    @TempDir
    Path classes;

    @Test
    void javacAloneAcceptsNull() {
        assertEquals(List.of(), compile(NULL_IN_NON_NULL, "-proc:none"));
    }

    @Test
    void nullnessCheckerRejectsNull() {
        List<String> errors = compile(NULL_IN_NON_NULL,
                "-processor", "org.checkerframework.checker.nullness.NullnessChecker");

        errors.forEach(System.out::println);
        assertEquals(2, errors.size());
        assertTrue(errors.get(0).startsWith("line 6: [assignment]"), errors.get(0));
        assertTrue(errors.get(1).startsWith("line 10: [argument]"), errors.get(1));
    }

    @Test
    void annotationBeforeQualifiedNameDoesNotCompile() {
        List<String> errors = compile("""
                import com.lotusteksolution.typeannotations.NonNull;

                class Demo {
                    @NonNull java.time.LocalDate date;
                }
                """, "-proc:none");

        errors.forEach(System.out::println);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).startsWith("line 4:"), errors.get(0));
    }

    @Test
    void annotationOnVoidMethodDoesNotCompile() {
        List<String> errors = compile("""
                import com.lotusteksolution.typeannotations.NonNull;

                class Demo {
                    @NonNull void run() { }
                }
                """, "-proc:none");

        errors.forEach(System.out::println);
        assertEquals(1, errors.size());
    }

    private List<String> compile(String source, String... extraOptions) {
        List<String> options = new ArrayList<>(List.of(
                "-d", classes.toString(), "-classpath", System.getProperty("java.class.path")));
        options.addAll(List.of(extraOptions));

        JavaFileObject file = new SimpleJavaFileObject(
                URI.create("string:///Demo.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        javac.getTask(null, null, diagnostics, options, null, List.of(file)).call();

        return diagnostics.getDiagnostics().stream()
                .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
                .map(d -> "line " + d.getLineNumber() + ": " + d.getMessage(Locale.ENGLISH))
                .toList();
    }
}
