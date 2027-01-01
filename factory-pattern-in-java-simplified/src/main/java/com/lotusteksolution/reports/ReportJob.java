package com.lotusteksolution.reports;

import java.util.Map;

public abstract class ReportJob {

    /** The factory method: each subclass decides which exporter the job uses. */
    protected abstract Exporter createExporter();

    public final String run(Map<String, Double> rows) {
        Exporter exporter = createExporter();
        rows.forEach(exporter::addRow);
        return exporter.result();
    }
}
