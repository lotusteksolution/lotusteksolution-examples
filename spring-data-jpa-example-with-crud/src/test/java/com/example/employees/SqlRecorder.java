package com.example.employees;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.hibernate.cfg.JdbcSettings;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

/** Keeps every SQL statement Hibernate sends, so tests can check them. */
@Component
public class SqlRecorder implements StatementInspector, HibernatePropertiesCustomizer {

    private final List<String> statements = new CopyOnWriteArrayList<>();

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(JdbcSettings.STATEMENT_INSPECTOR, this);
    }

    @Override
    public String inspect(String sql) {
        statements.add(sql);
        return sql;
    }

    public void clear() {
        statements.clear();
    }

    public List<String> statements() {
        return List.copyOf(statements);
    }

    /** The first word of each statement: "select", "insert", "update" or "delete". */
    public List<String> verbs() {
        return statements.stream().map(sql -> sql.substring(0, sql.indexOf(' '))).toList();
    }
}
