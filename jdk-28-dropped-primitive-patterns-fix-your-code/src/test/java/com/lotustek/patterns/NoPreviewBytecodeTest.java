package com.lotustek.patterns;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/** Fails the build if any compiled class still depends on preview features. */
class NoPreviewBytecodeTest {

    private static final int PREVIEW_MINOR_VERSION = 0xFFFF;

    @Test
    void noClassFileIsMarkedAsPreview() throws IOException {
        Path classes = Path.of("target", "classes");
        List<Path> classFiles;
        try (Stream<Path> walk = Files.walk(classes)) {
            classFiles = walk.filter(p -> p.toString().endsWith(".class")).toList();
        }
        assertFalse(classFiles.isEmpty(), "no class files found in " + classes);

        for (Path file : classFiles) {
            try (InputStream in = Files.newInputStream(file);
                 DataInputStream data = new DataInputStream(in)) {
                int magic = data.readInt();
                int minor = data.readUnsignedShort();
                assertTrue(magic == 0xCAFEBABE, file + " is not a class file");
                assertTrue(minor != PREVIEW_MINOR_VERSION,
                        file + " was compiled with --enable-preview; do a clean rebuild");
            }
        }
    }
}
