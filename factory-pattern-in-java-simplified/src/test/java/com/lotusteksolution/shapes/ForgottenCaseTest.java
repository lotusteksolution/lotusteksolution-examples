package com.lotusteksolution.shapes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the real javac on a copy of this project's sources, with TRIANGLE added to the enum. */
class ForgottenCaseTest {
    private static final Path SOURCES = Path.of("src/main/java/com/lotusteksolution/shapes");

    @TempDir
    Path src;
    @TempDir
    Path classes;

    @BeforeEach
    void copySources() throws IOException {
        try (var files = Files.list(SOURCES)) {
            for (Path file : files.toList()) {
                Files.copy(file, src.resolve(file.getFileName()));
            }
        }
    }

    @Test
    void forgettingTheNewShapeDoesNotCompile() throws IOException {
        assertEquals(List.of(), compile("ShapeFactory.java"));

        addTriangleToTheEnum();

        List<String> errors = compile("ShapeFactory.java");
        assertEquals(List.of("the switch expression does not cover all possible input values"), errors);
    }

    @Test
    void aDefaultBranchHidesTheForgottenShape() throws Exception {
        addTriangleToTheEnum();
        edit("ShapeFactory.java", "case SQUARE -> new Square(sizes[0]);",
                "default -> new Square(sizes[0]);");

        assertEquals(List.of(), compile("ShapeFactory.java"));
        assertEquals("Square[side=3.0]", createTriangle().toString());
    }

    @Test
    void anOldStyleSwitchStatementHidesItToo() throws Exception {
        addTriangleToTheEnum();
        Files.writeString(src.resolve("ShapeFactory.java"), """
                package com.lotusteksolution.shapes;
                public final class ShapeFactory {
                    public static Shape create(ShapeType type, double... sizes) {
                        Shape shape = null;
                        switch (type) {
                            case CIRCLE: shape = new Circle(sizes[0]); break;
                            case RECTANGLE: shape = new Rectangle(sizes[0], sizes[1]); break;
                            case SQUARE: shape = new Square(sizes[0]); break;
                        }
                        return shape;
                    }
                }
                """);

        assertEquals(List.of(), compile("ShapeFactory.java"));
        assertNull(createTriangle());
    }

    @Test
    void aStaleFactoryClassFailsAtRunTime() throws Exception {
        assertEquals(List.of(), compile("ShapeFactory.java"));
        addTriangleToTheEnum();
        assertEquals(List.of(), compile("ShapeType.java")); // the factory is not recompiled

        var error = assertThrows(InvocationTargetException.class, this::createTriangle);
        assertInstanceOf(MatchException.class, error.getCause());
    }

    private void addTriangleToTheEnum() throws IOException {
        edit("ShapeType.java", "SQUARE(1);", "SQUARE(1),\n    TRIANGLE(1);");
    }

    private void edit(String file, String from, String to) throws IOException {
        String code = Files.readString(src.resolve(file));
        assertTrue(code.contains(from), file + " no longer contains: " + from);
        Files.writeString(src.resolve(file), code.replace(from, to));
    }

    private List<String> compile(String file) throws IOException {
        var javac = ToolProvider.getSystemJavaCompiler();
        var problems = new DiagnosticCollector<JavaFileObject>();
        // Single files only see already compiled classes; the factory needs its sources too.
        List<Path> inputs = new ArrayList<>(List.of(src.resolve(file)));
        if (!file.equals("ShapeType.java")) {
            try (var all = Files.list(src)) {
                inputs = all.toList();
            }
        }
        try (var files = javac.getStandardFileManager(problems, Locale.ENGLISH, null)) {
            var options = List.of("--release", "21", "-d", classes.toString(), "-cp", classes.toString());
            javac.getTask(new StringWriter(), files, problems, options, null,
                    files.getJavaFileObjectsFromPaths(inputs)).call();
        }
        return problems.getDiagnostics().stream().map(d -> d.getMessage(Locale.ENGLISH)).toList();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object createTriangle() throws Exception {
        // No parent for app classes, so the freshly compiled copies are the ones that load.
        try (var loader = new URLClassLoader(new URL[] {classes.toUri().toURL()},
                ClassLoader.getPlatformClassLoader())) {
            Class type = loader.loadClass("com.lotusteksolution.shapes.ShapeType");
            Class<?> factory = loader.loadClass("com.lotusteksolution.shapes.ShapeFactory");
            Object triangle = Enum.valueOf(type, "TRIANGLE");
            return factory.getMethod("create", type, double[].class)
                    .invoke(null, triangle, new double[] {3});
        }
    }
}
