package com.lotustek.mysql84;

import static com.lotustek.mysql84.Rehearsal.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;

class ConfigTest {

    @Test
    void theOldConfigFailsOneOptionAtATime() {
        String cnf = read("conf/my-8.0.cnf");
        List<String> rejected = new ArrayList<>();
        Pattern unknown = Pattern.compile("unknown variable '([^=']+)");

        Matcher error = unknown.matcher(validateConfig(V84, cnf));
        while (error.find()) {
            String option = error.group(1);
            assertFalse(error.find(), "mysqld names only one bad option per run");
            rejected.add(option);
            cnf = cnf.replaceAll("(?m)^" + Pattern.quote(option) + "=.*\\R", "");
            error = unknown.matcher(validateConfig(V84, cnf));
        }

        assertEquals(List.of("default_authentication_plugin", "expire_logs_days",
                "master_info_repository", "relay_log_info_repository"), rejected);
    }

    @Test
    void theFixedConfigIsAcceptedByBothVersions() {
        String cnf = read("conf/my-8.4.cnf");
        assertFalse(validateConfig(V80, cnf).contains("[ERROR]"));
        assertFalse(validateConfig(V84, cnf).contains("[ERROR]"));
    }

    @Test
    void theComposeFileStartsEitherVersion() throws Exception {
        assertEquals("8.0.46", composeVersion(Map.of()));
        assertEquals("8.4.13", composeVersion(Map.of("MYSQL_VERSION", "8.4.13", "MYSQL_CNF", "my-8.4.cnf")));
    }

    private static String composeVersion(Map<String, String> env) throws Exception {
        docker();  // set up the client first: Compose and a parallel test can deadlock on Testcontainers' start-up locks
        try (ComposeContainer compose = new ComposeContainer(new File("compose.yaml"))
                .withEnv(env)
                .withExposedService("mysql", 3306,
                        Wait.forLogMessage(".*mysqld: ready for connections.*port: 3306 .*", 1))) {
            compose.start();
            return compose.getContainerByServiceName("mysql").orElseThrow()
                    .execInContainer("mysql", "-uroot", "-p" + ROOT_PASSWORD, "-Nse", "SELECT VERSION()")
                    .getStdout().trim();
        }
    }
}
