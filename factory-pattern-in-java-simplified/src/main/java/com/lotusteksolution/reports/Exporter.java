package com.lotusteksolution.reports;

/** Not sealed on purpose: other teams and jars may add their own. */
public interface Exporter {
    void addRow(String name, double value);

    String result();
}
