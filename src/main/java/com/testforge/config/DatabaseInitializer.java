package com.testforge.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private static final String SCHEMA_RESOURCE =
            "/database/schema-sqlite.sql";

    private DatabaseInitializer() {
    }

    public static void initialize() throws SQLException {
        String schema = loadSchema();

        try (Connection connection = DatabaseConfig.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA journal_mode = WAL");
                statement.execute("PRAGMA synchronous = NORMAL");
            }

            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                for (String sql : schema.split(";")) {
                    String command = sql.trim();
                    if (!command.isEmpty()) {
                        statement.execute(command);
                    }
                }
                connection.commit();
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static String loadSchema() throws SQLException {
        try (InputStream input =
                     DatabaseInitializer.class.getResourceAsStream(
                             SCHEMA_RESOURCE
                     )) {
            if (input == null) {
                throw new SQLException(
                        "SQLite schema resource was not found: " + SCHEMA_RESOURCE
                );
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new SQLException("Unable to read the SQLite schema.", exception);
        }
    }
}
