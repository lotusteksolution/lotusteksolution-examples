package com.lotustek.mysql84;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.startupcheck.StartupCheckStrategy;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerStatus;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Volume;

/** One throwaway data volume that is opened by MySQL 8.0 first and by MySQL 8.4 afterwards. */
final class Rehearsal implements AutoCloseable {

    static final String V80 = "mysql:8.0.46";
    static final String V84 = "mysql:8.4.13";
    static final String ROOT_PASSWORD = "rehearsal-root";

    private final String volume = "mysql84-rehearsal-" + UUID.randomUUID();
    private final List<GenericContainer<?>> containers = new ArrayList<>();

    Rehearsal() {
        docker().createVolumeCmd()
                .withName(volume)
                .withLabels(Map.of(  // lets Testcontainers remove the volume even if the run is aborted
                        DockerClientFactory.TESTCONTAINERS_LABEL, "true",
                        DockerClientFactory.TESTCONTAINERS_SESSION_ID_LABEL, DockerClientFactory.SESSION_ID))
                .exec();
    }

    /** Starts a server on the shared volume and waits until it accepts TCP connections. */
    GenericContainer<?> start(String image, String cnf, String... mysqldArgs) {
        GenericContainer<?> server = container(image, cnf, mysqldArgs)
                .withExposedPorts(3306)
                .waitingFor(Wait.forLogMessage(".*mysqld: ready for connections.*port: 3306 .*", 1)
                        .withStartupTimeout(Duration.ofMinutes(3)));
        server.start();
        return server;
    }

    /** Runs a server that is expected to give up, and returns its log. */
    String startAndExpectExit(String image, String cnf) {
        GenericContainer<?> server = container(image, cnf).withStartupCheckStrategy(new UntilExit());
        server.start();
        return server.getLogs();
    }

    private GenericContainer<?> container(String image, String cnf, String... mysqldArgs) {
        GenericContainer<?> server = new GenericContainer<>(image)
                .withEnv("MYSQL_ROOT_PASSWORD", ROOT_PASSWORD)
                .withCreateContainerCmdModifier(cmd -> cmd.getHostConfig()
                        .withBinds(new Bind(volume, new Volume("/var/lib/mysql"))))
                .withCopyToContainer(Transferable.of(read("conf/" + cnf), 0644),
                        "/etc/mysql/conf.d/rehearsal.cnf")
                .withCommand(mysqldArgs);
        containers.add(server);
        return server;
    }

    /** Asks mysqld to parse a config and exit. No data directory is involved. Empty result = accepted. */
    static String validateConfig(String image, String cnfText) {
        try (GenericContainer<?> server = new GenericContainer<>(image)
                .withCreateContainerCmdModifier(cmd -> cmd.withEntrypoint("mysqld"))
                .withCommand("--validate-config", "--user=mysql")
                .withCopyToContainer(Transferable.of(cnfText, 0644), "/etc/mysql/conf.d/rehearsal.cnf")
                .withStartupCheckStrategy(new UntilExit())) {
            server.start();
            return server.getLogs();
        }
    }

    /** Like "docker compose stop": lets InnoDB shut down cleanly before the next version opens the files. */
    static void stop(GenericContainer<?> server) {
        docker().stopContainerCmd(server.getContainerId()).withTimeout(60).exec();
        server.stop();
    }

    /** Runs SQL as root through the mysql client inside the container; returns stdout and stderr. */
    static String sql(GenericContainer<?> server, String sql) {
        return sqlAs(server, "root", ROOT_PASSWORD, sql);
    }

    static String sqlAs(GenericContainer<?> server, String user, String password, String sql) {
        try {
            ExecResult result = server.execInContainer(
                    "mysql", "-u" + user, "-p" + password, "--batch", "--skip-column-names", "-e", sql);
            return (result.getStdout() + result.getStderr())
                    .replaceAll("mysql: \\[Warning].*\\R", "").trim();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    /** Connects over TCP the way an application does. */
    static Connection connect(GenericContainer<?> server, String user, String password, String options)
            throws SQLException {
        String url = "jdbc:mysql://" + server.getHost() + ":" + server.getMappedPort(3306) + "/?" + options;
        return DriverManager.getConnection(url, user, password);
    }

    static String read(String file) {
        try {
            return Files.readString(Path.of(file));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    static DockerClient docker() {
        return DockerClientFactory.instance().client();
    }

    @Override
    public void close() {
        containers.forEach(GenericContainer::stop);
        docker().removeVolumeCmd(volume).exec();
    }

    /** Testcontainers treats an early exit as an error; here the exit is what we are waiting for. */
    private static final class UntilExit extends StartupCheckStrategy {
        UntilExit() {
            withTimeout(Duration.ofMinutes(2));
        }

        @Override
        public StartupStatus checkStartupState(DockerClient client, String containerId) {
            return DockerStatus.isContainerStopped(getCurrentState(client, containerId))
                    ? StartupStatus.SUCCESSFUL
                    : StartupStatus.NOT_YET_KNOWN;
        }
    }
}
