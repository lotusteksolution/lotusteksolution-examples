package com.example.wallet;

import java.time.LocalDate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SingleRun {

    private final JdbcClient jdbc;

    public SingleRun(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // "Not at the same time": the lock disappears with the transaction, so it cannot leak
    @Transactional
    public boolean ifNotRunning(String jobName, Runnable work) {
        boolean locked = jdbc.sql("SELECT pg_try_advisory_xact_lock(hashtextextended(:job, 0))")
                .param("job", jobName)
                .query(Boolean.class).single();
        if (locked) {
            work.run();
        }
        return locked;
    }

    // "Only once per day": the primary key remembers the run after it finished
    @Transactional
    public boolean oncePerDay(String jobName, LocalDate day, Runnable work) {
        int inserted = jdbc.sql("""
                INSERT INTO job_runs (job_name, run_date) VALUES (:job, :day)
                ON CONFLICT DO NOTHING
                """)
                .param("job", jobName).param("day", day)
                .update();
        if (inserted == 1) {
            work.run();
        }
        return inserted == 1;
    }
}
