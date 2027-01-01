package com.lotusteksolution.reports;

public class CsvReportJob extends ReportJob {
    @Override
    protected Exporter createExporter() {
        return new CsvExporter();
    }
}
