package com.example.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Feeds small programs to the real compiler, so the rules in the article are checked, not remembered. */
class CompilerRulesTest {

    private static final String UNNAMED = method("if (o instanceof P(String a, _)) {}");

    private static String method(String body) {
        return """
                import java.util.*;
                class Demo {
                    record P(Object a, Object b) {}
                    void run(Object o, List<String> list) throws Exception { %s }
                }
                """.formatted(body);
    }

    private static void assertError(String expected, List<String> messages) {
        assertTrue(messages.stream().anyMatch(m -> m.startsWith("ERROR: " + expected)), messages::toString);
    }

    @Test
    void java21RejectsUnderscoreAndJava22AcceptsIt() {
        assertError("unnamed variables are not supported in -source 21", Javac.compile(UNNAMED, "--release", "21"));
        assertEquals(List.of(), Javac.compile(UNNAMED, "--release", "22"));
    }

    @Test
    void newerJdkCannotEnableJava21Preview() {
        assertError("invalid source release 21 with --enable-preview",
                Javac.compile(UNNAMED, "--release", "21", "--enable-preview"));
    }

    @Test
    void typePatternsWorkOnJava21() {
        assertEquals(List.of(), Javac.compile(
                method("switch (o) { case P p -> list.add(\"\" + p.a()); default -> {} }"), "--release", "21"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "class Demo { int _ = 1; }",
            "class Demo { void run(int _) {} }",
            "class Demo { void run(Object o) { if (o instanceof _) {} } }",
            "class Demo { void run(Object o) { switch (o) { case _ -> {} } } }",
            "class Demo { void run(Object o) { var _ = o; System.out.println(_); } }"
    })
    void placesWhereUnderscoreIsNotAllowed(String source) {
        assertError("underscore not allowed here", Javac.compile(source));
    }

    @Test
    void oneUnderscorePerComponent() {
        assertError("incorrect number of nested patterns", Javac.compile(method("if (o instanceof P(_)) {}")));
    }

    @Test
    void namedPatternsCannotShareALabel() {
        assertError("illegal fall-through from a pattern",
                Javac.compile(method("switch (o) { case String s, Integer i -> {} default -> {} }")));
        assertEquals(List.of(),
                Javac.compile(method("switch (o) { case String _, Integer _ -> {} default -> {} }")));
    }

    @Test
    void unnamedResourceSilencesTheLintWarning() {
        String named = method("try (var reader = new java.io.StringReader(\"\")) {}");
        String unnamed = method("try (var _ = new java.io.StringReader(\"\")) {}");

        assertTrue(Javac.compile(named, "-Xlint:try").toString().contains("never referenced"));
        assertEquals(List.of(), Javac.compile(unnamed, "-Xlint:try"));
    }

    @Test
    void defaultHidesANewTypeButUnderscoreDoesNot() {
        // Chat was just added to the sealed interface; nobody updated the switch.
        String source = """
                class Demo {
                    sealed interface N {}
                    record Email() implements N {}
                    record Sms() implements N {}
                    record Chat() implements N {}
                    String queue(N n) {
                        return switch (n) {
                            case Email _ -> "bulk";
                            %s -> "realtime";
                        };
                    }
                }
                """;

        assertEquals(List.of(), Javac.compile(source.formatted("default")));
        assertError("the switch expression does not cover all possible input values",
                Javac.compile(source.formatted("case Sms _")));
    }
}
