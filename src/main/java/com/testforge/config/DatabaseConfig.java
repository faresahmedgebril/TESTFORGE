package com.testforge.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DatabaseConfig {

    private static final String CONFIG_DIRECTORY = ".testforge";
    private static final String CONFIG_FILE = "config.properties";

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        String url = resolveDatabaseUrl();
        prepareDatabaseDirectory(url);

        Connection connection = DriverManager.getConnection(url);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
            return connection;
        } catch (SQLException exception) {
            try {
                connection.close();
            } catch (SQLException closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
    }

    private static String resolveDatabaseUrl() throws SQLException {
        Properties properties = loadProperties();
        String url = System.getProperty("testforge.db.url");

        if (url == null || url.isBlank()) {
            url = System.getenv("TESTFORGE_DB_URL");
        }
        if (url == null || url.isBlank()) {
            url = properties.getProperty("db.url");
        }
        if (url == null || url.isBlank()) {
            Path databaseFile = Path.of(
                    System.getProperty("user.home"),
                    CONFIG_DIRECTORY,
                    "testforge.db"
            ).toAbsolutePath();
            url = "jdbc:sqlite:" + databaseFile.toString().replace('\\\\', '/');
        }

        url = url.trim();
        if (!url.startsWith("jdbc:sqlite:")) {
            throw new SQLException(
                    "TESTFORGE uses SQLite. Configure db.url with a jdbc:sqlite: URL."
            );
        }
        return url;
    }

    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();
        Path file = Path.of(
                System.getProperty("user.home"),
                CONFIG_DIRECTORY,
                CONFIG_FILE
        );

        if (Files.isRegularFile(file)) {
            try (var input = Files.newInputStream(file)) {
                properties.load(input);
            } catch (IOException exception) {
                throw new SQLException(
                        "Cannot read database configuration file: " + file,
                        exception
                );
            }
        }
        return properties;
    }

    private static void prepareDatabaseDirectory(String url)
            throws SQLException {
        String location = url.substring("jdbc:sqlite:".length());
        int queryIndex = location.indexOf('?');
        if (queryIndex >= 0) {
            location = location.substring(0, queryIndex);
        }

        if (location.isBlank()
                || location.equals(":memory:")
                || location.startsWith("file:")) {
            return;
        }

        try {
            Path parent = Path.of(location).toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException | RuntimeException exception) {
            throw new SQLException(
                    "Cannot create the SQLite database directory.",
                    exception
            );
        }
    }
}
