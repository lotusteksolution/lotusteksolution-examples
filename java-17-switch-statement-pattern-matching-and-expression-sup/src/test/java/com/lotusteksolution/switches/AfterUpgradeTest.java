package com.lotusteksolution.switches;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.api.io.TempDir;

/** preview/java21 is the version to use after the upgrade. javac 17 must reject it. */
@EnabledForJreRange(min = JRE.JAVA_17, max = JRE.JAVA_17)
class AfterUpgradeTest {

    @Test
    void whenGuardFailsOn17EvenWithTheFlag(@TempDir Path out) throws Exception {
        String source = Files.readString(Path.of("preview", "java21", "PatternSwitch.java"));

        assertFalse(Javac.compile(out, "PatternSwitch", source, "--enable-preview").isEmpty());
    }
}
