package com.example.logs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogSourceTest {

    static class OldFileLogSource extends LogSource {
        private final String fileName;

        OldFileLogSource(String fileName) {
            super();
            this.fileName = fileName;
        }

        @Override
        protected String describe() {
            return "file:" + fileName;
        }
    }

    @Test
    void superFirstLeavesTheFieldNull() {
        assertEquals("file:null", new OldFileLogSource("app.log").label());
    }

    @Test
    void fieldFirstFixesTheLabel() {
        assertEquals("file:app.log", new FileLogSource("app.log").label());
    }

    @Test
    void badInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FileLogSource("app.txt"));
    }
}
