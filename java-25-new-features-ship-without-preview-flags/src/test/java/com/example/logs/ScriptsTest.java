package com.example.logs;

import module java.base;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Runs the files in scripts/ the way a reader does: java File.java */
class ScriptsTest {

    @Test
    void countLevelsRunsWithoutAClass() throws Exception {
        assertEquals(
                List.of("ERROR 1", "INFO 2", "WARN 1"),
                java("scripts/CountLevels.java", "scripts/sample.log"));
    }

    @Test
    void compactHeadersShrinkSmallObjects() throws Exception {
        assertEquals(List.of("24 bytes per object"),
                java("-XX:-UseCompactObjectHeaders", "scripts/ObjectSize.java"));
        assertEquals(List.of("16 bytes per object"),
                java("-XX:+UseCompactObjectHeaders", "scripts/ObjectSize.java"));
    }

    private static List<String> java(String... args) throws Exception {
        var command = new ArrayList<String>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(List.of(args));
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        List<String> output = process.inputReader().lines().toList();
        assertEquals(0, process.waitFor(), () -> String.join("\n", output));
        return output;
    }
}
