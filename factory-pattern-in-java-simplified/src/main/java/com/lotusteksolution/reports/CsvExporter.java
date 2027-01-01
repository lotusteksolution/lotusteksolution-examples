package com.lotusteksolution.reports;

public class CsvExporter implements Exporter {
    private final StringBuilder out = new StringBuilder("name,value\n");

    @Override
    public void addRow(String name, double value) {
        out.append(name).append(',').append(value).append('\n');
    }

    @Override
    public String result() {
        return out.toString();
    }
}
