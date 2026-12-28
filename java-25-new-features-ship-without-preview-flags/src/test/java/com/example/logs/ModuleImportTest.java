package com.example.logs;

import module java.base;
import module java.sql;
import java.util.Date; // both modules have a Date, so pick one
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModuleImportTest {

    @Test
    void singleTypeImportWinsOverModuleImports() {
        assertEquals("java.util.Date", new Date().getClass().getName());
    }
}
