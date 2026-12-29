package com.lotustek.mysql84;

import static com.lotustek.mysql84.Rehearsal.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class UpgradeTest {

    @Test
    void auditFixUpgrade() throws SQLException {
        try (Rehearsal rehearsal = new Rehearsal()) {
            var old = rehearsal.start(V80, "my-8.0.cnf");
            sql(old, read("sql/00-seed-legacy.sql"));
            assertEquals("""
                    non-unique foreign key\tshop.fk_stock_sku
                    old login\troot@%
                    old login\troot@localhost
                    old login\tshop_app@%
                    old replication syntax\tshop.replica_lag""", sorted(sql(old, read("sql/01-audit.sql"))));

            assertEquals("", sql(old, read("sql/02-fix-on-8.0.sql")));
            assertEquals("", sql(old, read("sql/01-audit.sql")));
            stop(old);

            var upgraded = rehearsal.start(V84, "my-8.4.cnf");
            assertTrue(upgraded.getLogs().contains("Server upgrade from '80046' to '80413' completed"));
            assertEquals("MUG-01\t12", sql(upgraded, "SELECT sku, qty FROM shop.stock"));
            assertEquals("", sql(upgraded, "CALL shop.replica_lag()"));
            connect(upgraded, "shop_app", "app-secret", "sslMode=REQUIRED").close();
            stop(upgraded);

            String log = rehearsal.startAndExpectExit(V80, "my-8.0.cnf");
            assertTrue(log.contains("Invalid MySQL server downgrade: Cannot downgrade from 80413 to 80046"), log);
        }
    }

    @Test
    void oldLoginsAreLockedOutIncludingRoot() throws SQLException {
        try (Rehearsal rehearsal = new Rehearsal()) {
            var old = rehearsal.start(V80, "my-8.0.cnf");
            sql(old, "CREATE USER 'shop_app'@'%' IDENTIFIED BY 'app-secret'");
            stop(old);

            var upgraded = rehearsal.start(V84, "my-8.4.cnf");
            String error = "ERROR 1524 (HY000): Plugin 'mysql_native_password' is not loaded";
            assertEquals(error, sqlAs(upgraded, "shop_app", "app-secret", "SELECT 1"));
            assertEquals(error, sql(upgraded, "SELECT 1"));
            stop(upgraded);

            var rescue = rehearsal.start(V84, "my-8.4.cnf", "--mysql-native-password=ON");
            assertEquals("", sql(rescue, """
                    ALTER USER 'shop_app'@'%' IDENTIFIED WITH caching_sha2_password BY 'app-secret';
                    ALTER USER 'root'@'%' IDENTIFIED WITH caching_sha2_password BY 'rehearsal-root';
                    ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY 'rehearsal-root';
                    """));
            stop(rescue);

            var clean = rehearsal.start(V84, "my-8.4.cnf");
            assertEquals("1", sql(clean, "SELECT 1"));
            connect(clean, "shop_app", "app-secret", "sslMode=REQUIRED").close();
        }
    }

    @Test
    void aWarmPasswordCacheHidesABrokenLoginUntilTheRestart() throws SQLException {
        try (Rehearsal rehearsal = new Rehearsal()) {
            var old = rehearsal.start(V80, "my-8.0.cnf");
            sql(old, "CREATE USER 'shop_app'@'%' IDENTIFIED WITH caching_sha2_password BY 'app-secret'");

            connect(old, "shop_app", "app-secret", "sslMode=REQUIRED").close();  // fills the cache
            connect(old, "shop_app", "app-secret", "sslMode=DISABLED").close();  // works, so it looks fine
            stop(old);

            var upgraded = rehearsal.start(V84, "my-8.4.cnf");                   // the cache is empty again
            SQLException error = assertThrows(SQLException.class,
                    () -> connect(upgraded, "shop_app", "app-secret", "sslMode=DISABLED"));
            assertTrue(error.getMessage().contains("Public Key Retrieval is not allowed"), error.getMessage());

            connect(upgraded, "shop_app", "app-secret", "sslMode=REQUIRED").close();
        }
    }

    @Test
    void oneOldStatementInAProcedureStopsTheUpgrade() {
        try (Rehearsal rehearsal = new Rehearsal()) {
            var old = rehearsal.start(V80, "my-8.4.cnf");
            sql(old, "CREATE DATABASE ops; CREATE PROCEDURE ops.replica_lag() SHOW SLAVE STATUS");
            stop(old);

            String log = rehearsal.startAndExpectExit(V84, "my-8.4.cnf");
            assertTrue(log.contains("Error in parsing Routine 'ops'.'replica_lag' during upgrade"), log);
            assertTrue(log.contains("Data Dictionary initialization failed"), log);

            var again = rehearsal.start(V80, "my-8.4.cnf");
            assertEquals("", sql(again, "DROP PROCEDURE ops.replica_lag"));
        }
    }

    @Test
    void dualPasswordsCannotBridgeAPluginChange() {
        try (Rehearsal rehearsal = new Rehearsal()) {
            var old = rehearsal.start(V80, "my-8.0.cnf");
            sql(old, "CREATE USER 'shop_app'@'%' IDENTIFIED BY 'app-secret'");
            String result = sql(old, "ALTER USER 'shop_app'@'%' IDENTIFIED WITH caching_sha2_password"
                    + " BY 'new-secret' RETAIN CURRENT PASSWORD");
            assertTrue(result.contains("ERROR 3894"), result);
        }
    }

    private static String sorted(String lines) {
        return String.join("\n", lines.lines().sorted().toList());
    }
}
