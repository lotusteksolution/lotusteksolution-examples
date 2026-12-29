package com.lotustek.mysql84;

import static com.lotustek.mysql84.Rehearsal.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

class ReplicationTest {

    static final List<String> REMOVED = List.of(
            "SHOW SLAVE STATUS", "SHOW SLAVE HOSTS", "START SLAVE", "STOP SLAVE", "RESET SLAVE",
            "CHANGE MASTER TO MASTER_HOST='h'", "SHOW MASTER STATUS", "SHOW MASTER LOGS", "RESET MASTER");

    static final List<String> WORKS_ON_BOTH = List.of(
            "SHOW REPLICA STATUS", "SHOW REPLICAS", "START REPLICA", "STOP REPLICA", "RESET REPLICA",
            "CHANGE REPLICATION SOURCE TO SOURCE_HOST='h'", "SHOW BINARY LOGS");

    static final List<String> ONLY_ON_84 = List.of("SHOW BINARY LOG STATUS", "RESET BINARY LOGS AND GTIDS");

    @Test
    void onlyTwoReplacementsHaveToWaitFor84() {
        try (Rehearsal a = new Rehearsal(); Rehearsal b = new Rehearsal()) {
            var old = a.start(V80, "my-8.4.cnf");
            REMOVED.forEach(statement -> assertTrue(parses(old, statement), statement));
            WORKS_ON_BOTH.forEach(statement -> assertTrue(parses(old, statement), statement));
            ONLY_ON_84.forEach(statement -> assertFalse(parses(old, statement), statement));
            stop(old);

            var current = b.start(V84, "my-8.4.cnf");
            REMOVED.forEach(statement -> assertFalse(parses(current, statement), statement));
            WORKS_ON_BOTH.forEach(statement -> assertTrue(parses(current, statement), statement));
            ONLY_ON_84.forEach(statement -> assertTrue(parses(current, statement), statement));
        }
    }

    @Test
    void an84ReplicaNeedsThePublicKeyToFollowAn80Source() throws InterruptedException {
        try (Rehearsal a = new Rehearsal(); Rehearsal b = new Rehearsal()) {
            var source = a.start(V80, "my-8.4.cnf", "--server-id=1");
            sql(source, """
                    CREATE USER 'repl'@'%' IDENTIFIED WITH caching_sha2_password BY 'repl-secret';
                    GRANT REPLICATION SLAVE ON *.* TO 'repl'@'%';
                    RESET MASTER;
                    CREATE DATABASE shop;
                    """);
            String host = source.getContainerInfo().getNetworkSettings().getNetworks()
                    .values().iterator().next().getIpAddress();

            var replica = b.start(V84, "my-8.4.cnf", "--server-id=2");
            sql(replica, """
                    CHANGE REPLICATION SOURCE TO SOURCE_HOST='%s', SOURCE_USER='repl',
                      SOURCE_PASSWORD='repl-secret', SOURCE_LOG_FILE='binlog.000001', SOURCE_LOG_POS=4;
                    START REPLICA;
                    """.formatted(host));
            await(replica, "SELECT last_error_message FROM performance_schema.replication_connection_status",
                    "Authentication requires secure connection");

            sql(replica, """
                    STOP REPLICA;
                    CHANGE REPLICATION SOURCE TO GET_SOURCE_PUBLIC_KEY = 1;
                    START REPLICA;
                    """);
            await(replica, "SHOW DATABASES LIKE 'shop'", "shop");
        }
    }

    private static boolean parses(GenericContainer<?> server, String statement) {
        return !sql(server, statement).contains("ERROR 1064");
    }

    private static void await(GenericContainer<?> server, String query, String expected)
            throws InterruptedException {
        String result = "";
        for (int i = 0; i < 60; i++) {
            result = sql(server, query);
            if (result.contains(expected)) {
                return;
            }
            Thread.sleep(500);
        }
        fail("Expected \"" + expected + "\" but got: " + result);
    }
}
