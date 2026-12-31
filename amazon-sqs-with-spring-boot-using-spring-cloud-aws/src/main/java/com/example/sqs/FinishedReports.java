package com.example.sqs;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class FinishedReports {

    private final JdbcClient jdbc;

    public FinishedReports(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean contains(String reportId) {
        return jdbc.sql("SELECT COUNT(*) FROM finished_report WHERE report_id = ?")
                .param(reportId)
                .query(Integer.class)
                .single() > 0;
    }

    public void add(String reportId) {
        jdbc.sql("INSERT INTO finished_report (report_id) VALUES (?)")
                .param(reportId)
                .update();
    }
}
