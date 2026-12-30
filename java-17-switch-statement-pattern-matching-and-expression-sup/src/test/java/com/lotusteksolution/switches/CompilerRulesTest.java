package com.lotusteksolution.switches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.api.io.TempDir;

/** Asks the real compiler and JVM what Java 17 accepts. */
@EnabledForJreRange(min = JRE.JAVA_17, max = JRE.JAVA_17)
class CompilerRulesTest {

    @TempDir
    Path out;

    @Test
    void patternSwitchNeedsThePreviewFlag() throws Exception {
        String source = patternSwitch();

        List<String> errors = Javac.compile(out, "PatternSwitch", source);

        assertTrue(errors.get(0).startsWith(
                "patterns in switch statements are a preview feature and are disabled by default."), errors.toString());
        assertEquals(List.of(), Javac.compile(out, "PatternSwitch", source, "--enable-preview"));
    }

    @Test
    void previewClassDoesNotLoadInANormalJvm() throws Exception {
        Javac.compile(out, "PatternSwitch", patternSwitch(), "--enable-preview");

        try (var loader = loader()) {
            var error = assertThrows(UnsupportedClassVersionError.class, () -> loader.loadClass("PatternSwitch"));
            assertTrue(error.getMessage().contains("class file version 61.65535"), error.getMessage());
        }
    }

    @Test
    void previewClassRunsWithTheRuntimeFlag() throws Exception {
        Javac.compile(out, "PatternSwitch", patternSwitch(), "--enable-preview");

        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, "--enable-preview", "-cp", out.toString(), "PatternSwitch").start();
        String printed = new String(process.getInputStream().readAllBytes());

        assertEquals(0, process.waitFor());
        assertEquals("Integer value 123", printed.trim());
    }

    @Test
    void expressionMustCoverEveryConstantButStatementNeedNot() throws Exception {
        String expression = """
                import com.lotusteksolution.switches.OrderStatus;
                class A {
                    String text(OrderStatus status) {
                        return switch (status) {
                            case NEW, PAID -> "Preparing";
                            case SHIPPED -> "On its way";
                        };
                    }
                }
                """;
        String statement = """
                import com.lotusteksolution.switches.OrderStatus;
                class B {
                    void print(OrderStatus status) {
                        switch (status) {
                            case NEW, PAID -> System.out.println("Preparing");
                            case SHIPPED -> System.out.println("On its way");
                        }
                    }
                }
                """;

        assertEquals(List.of("the switch expression does not cover all possible input values"),
                Javac.compile(out, "A", expression));
        assertEquals(List.of(), Javac.compile(out, "B", statement));
    }

    @Test
    void constantAddedWithoutRecompilingTheSwitchFailsAtRuntime() throws Exception {
        Javac.compile(out, "Status", "public enum Status { NEW, SHIPPED }");
        Javac.compile(out, "Labels", """
                public class Labels {
                    public static String of(Status status) {
                        return switch (status) {
                            case NEW -> "New";
                            case SHIPPED -> "Shipped";
                        };
                    }
                }
                """);
        // A new version of the enum's jar arrives; Labels is not rebuilt.
        Javac.compile(out, "Status", "public enum Status { NEW, SHIPPED, RETURNED }");

        try (var loader = loader()) {
            Class<?> status = loader.loadClass("Status");
            Object returned = status.getEnumConstants()[2];
            var method = loader.loadClass("Labels").getMethod("of", status);

            var thrown = assertThrows(InvocationTargetException.class, () -> method.invoke(null, returned));
            assertEquals(IncompatibleClassChangeError.class, thrown.getCause().getClass());
        }
    }

    @Test
    void matchWithAMissingTypeDoesNotCompile() throws Exception {
        List<String> errors = Javac.compile(out, "C", """
                import com.lotusteksolution.switches.Delivery;
                class C {
                    String text(Delivery delivery) {
                        return delivery.match(courier -> "Courier", pickup -> "Pickup");
                    }
                }
                """);
        assertEquals(1, errors.size());
    }

    private static String patternSwitch() throws IOException {
        return Files.readString(Path.of("preview", "java17", "PatternSwitch.java"));
    }

    private URLClassLoader loader() throws Exception {
        return new URLClassLoader(new URL[] {out.toUri().toURL()}, null);
    }
}
