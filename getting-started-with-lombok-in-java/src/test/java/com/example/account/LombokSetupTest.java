package com.example.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the real javac on small Lombok classes to show which setups work. */
class LombokSetupTest {

    private static final String USER = """
            import lombok.Data;

            @Data
            class User {
                private String name;

                static String nameOf(User user) {
                    return user.getName();
                }
            }
            """;

    private static final String BOOK = """
            import lombok.*;

            @NoArgsConstructor
            @AllArgsConstructor
            class Book {
                private String title;
                private final String isbn;
            }
            """;

    private static final String CAR = """
            import lombok.*;

            @Builder
            @NoArgsConstructor
            class Car {
                private String make;
            }
            """;

    @TempDir
    Path classes;

    @Test
    void lombokOnTheClasspathAloneIsIgnored() throws Exception {
        String errors = compile("User", USER);

        assertTrue(errors.contains("cannot find symbol"), errors);
        assertTrue(errors.contains("getName()"), errors);
    }

    @Test
    void processorPathMakesLombokRun() throws Exception {
        assertEquals("", compile("User", USER, "-processorpath", lombokJar()));
    }

    @Test
    void procFullMakesLombokRun() throws Exception {
        assertEquals("", compile("User", USER, "-proc:full"));
    }

    @Test
    void noArgsConstructorCannotLeaveAFinalFieldEmpty() throws Exception {
        String errors = compile("Book", BOOK, "-processorpath", lombokJar());

        assertTrue(errors.contains("isbn"), errors);
    }

    @Test
    void builderWithOnlyANoArgsConstructorDoesNotCompile() throws Exception {
        String errors = compile("Car", CAR, "-processorpath", lombokJar());

        assertTrue(errors.contains("cannot be applied to given types"), errors);
    }

    /** Returns what javac printed: an empty string means it compiled cleanly. */
    private String compile(String className, String source, String... extraOptions) throws Exception {
        List<String> options = new ArrayList<>(
                List.of("-classpath", lombokJar(), "-d", classes.toString()));
        options.addAll(List.of(extraOptions));

        JavaFileObject file = new SimpleJavaFileObject(
                URI.create("string:///" + className + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };

        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        StringWriter output = new StringWriter();
        boolean compiled = javac.getTask(output, null, null, options, null, List.of(file)).call();
        System.out.println(className + " " + List.of(extraOptions) + " compiled=" + compiled + "\n" + output);
        return output.toString();
    }

    private static String lombokJar() throws Exception {
        return Path.of(lombok.Data.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                .toString();
    }
}
