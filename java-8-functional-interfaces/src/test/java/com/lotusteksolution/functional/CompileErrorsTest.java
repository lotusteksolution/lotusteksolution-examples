package com.lotusteksolution.functional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CompileErrorsTest {

    @TempDir
    Path classesDir;

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            CheckedException   | unreported exception java.io.IOException; must be caught or declared to be thrown
            ChangedLocal       | local variables referenced from a lambda expression must be final or effectively final
            AmbiguousOverload  | reference to sortBy is ambiguous
            TwoAbstractMethods | Unexpected @FunctionalInterface annotation
            """)
    void brokenLambdaFailsWithThisMessage(String className, String expected) throws Exception {
        String source = Files.readString(Path.of("src/test/resources/broken", className + ".java"));

        List<String> errors = compile(className, source);

        assertFalse(errors.isEmpty(), "should not compile");
        assertTrue(errors.get(0).contains(expected), errors.toString());
    }

    @Test
    void writingTheParameterTypeAlsoFixesTheAmbiguousCall() throws Exception {
        String source = Files.readString(Path.of("src/test/resources/broken/AmbiguousOverload.java"));

        String fixed = source.replace("sortBy(order -> order.id())", "sortBy((Order order) -> order.id())");

        assertEquals(List.of(), compile("AmbiguousOverload", fixed));
    }

    private List<String> compile(String className, String source) throws Exception {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> problems = new DiagnosticCollector<>();
        String projectClasses = Path.of(Order.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toString();
        JavaFileObject file = new SimpleJavaFileObject(
                URI.create("string:///" + className + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };

        javac.getTask(null, null, problems,
                List.of("-classpath", projectClasses, "-d", classesDir.toString(), "-proc:none"),
                null, List.of(file)).call();

        List<String> errors = problems.getDiagnostics().stream()
                .filter(problem -> problem.getKind() == Diagnostic.Kind.ERROR)
                .map(problem -> problem.getMessage(Locale.ENGLISH))
                .toList();
        errors.forEach(error -> System.out.println(className + ": " + error));
        return errors;
    }
}
