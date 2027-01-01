package com.lotusteksolution.reports;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ExporterTest {

    @Test
    void newExportersPlugInWithoutTouchingTheRegistry() {
        class CountingExporter implements Exporter {
            private int rows;

            @Override
            public void addRow(String name, double value) {
                rows++;
            }

            @Override
            public String result() {
                return rows + " rows";
            }
        }
        var registry = new ExporterRegistry()
                .register("csv", CsvExporter::new)
                .register("count", CountingExporter::new);

        Exporter exporter = registry.create("count");
        exporter.addRow("a", 1);

        assertEquals("1 rows", exporter.result());
    }

    @Test
    void aConstructorReferenceGivesAFreshObjectEachTime() {
        var registry = new ExporterRegistry().register("csv", CsvExporter::new);

        registry.create("csv").addRow("first report", 1);

        assertEquals("name,value\n", registry.create("csv").result());
    }

    @Test
    void sharingOneInstanceLeaksRowsIntoTheNextReport() {
        CsvExporter shared = new CsvExporter();
        var registry = new ExporterRegistry().register("csv", () -> shared);

        registry.create("csv").addRow("first report", 1);

        assertEquals("name,value\nfirst report,1.0\n", registry.create("csv").result());
    }

    @Test
    void unknownAndDuplicateNamesFailLoudly() {
        var registry = new ExporterRegistry().register("csv", CsvExporter::new);

        var error = assertThrows(IllegalArgumentException.class, () -> registry.create("pdf"));
        assertEquals("Unknown exporter: pdf. Registered: [csv]", error.getMessage());
        assertThrows(IllegalStateException.class, () -> registry.register("csv", CsvExporter::new));
    }

    @Test
    void theSubclassPicksTheExporter() {
        assertEquals("name,value\narea,12.0\n", new CsvReportJob().run(Map.of("area", 12.0)));
    }
}
