package com.lotusteksolution.sequenced;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles java17-trap/PrintLatest.java for Java 17 in two ways. */
class ReleaseFlagTest {

    @TempDir
    Path output;

    private final StringWriter messages = new StringWriter();

    @Test
    void sourceAndTargetLetTheJava21MethodThrough() throws IOException {
        assertTrue(compile("-source", "17", "-target", "17"));
        assertFalse(messages.toString().contains("error:"));
    }

    @Test
    void releaseCatchesTheJava21MethodAtCompileTime() throws IOException {
        assertFalse(compile("--release", "17"));
        assertTrue(messages.toString().contains("cannot find symbol"));
        assertTrue(messages.toString().contains("getLast()"));
    }

    private boolean compile(String... flags) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        try (var files = compiler.getStandardFileManager(null, null, null)) {
            List<String> options = new ArrayList<>(List.of(flags));
            options.addAll(List.of("-d", output.toString()));
            var sources = files.getJavaFileObjects(Path.of("java17-trap", "PrintLatest.java"));
            return compiler.getTask(messages, files, null, options, null, sources).call();
        }
    }
}
