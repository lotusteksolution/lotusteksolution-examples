package com.example.awsconfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.function.Supplier;

import org.springframework.jdbc.datasource.AbstractDataSource;
import software.amazon.awssdk.core.exception.SdkException;

/** Opens connections with the cached secret and re-reads it when the login is rejected. */
public class RotatingSecretDataSource extends AbstractDataSource {

    private final String url;
    private final String secretId;
    private final DbSecretService secrets;

    public RotatingSecretDataSource(String url, String secretId, DbSecretService secrets) {
        this.url = url;
        this.secretId = secretId;
        this.secrets = secrets;
    }

    @Override
    public Connection getConnection() throws SQLException {
        DbCredentials cached = load(() -> secrets.get(secretId));
        try {
            return getConnection(cached.username(), cached.password());
        } catch (SQLException e) {
            if (!isLoginRejected(e)) {
                throw e;
            }
            DbCredentials fresh = load(() -> secrets.refresh(secretId, cached));
            if (fresh.equals(cached)) {
                throw e; // the secret has not changed, so a retry cannot help
            }
            return getConnection(fresh.username(), fresh.password());
        }
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    // SQLState class 28 = invalid authorization (PostgreSQL 28P01, MySQL and H2 28000)
    private static boolean isLoginRejected(SQLException e) {
        return e.getSQLState() != null && e.getSQLState().startsWith("28");
    }

    // A pool expects SQLException from a DataSource, not an AWS runtime exception
    private DbCredentials load(Supplier<DbCredentials> call) throws SQLException {
        try {
            return call.get();
        } catch (SdkException e) {
            throw new SQLException("Could not read secret " + secretId, e);
        }
    }
}
