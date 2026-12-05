package com.testforge.config;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {
    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/testforge?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    private DatabaseConfig() { }

    public static Connection getConnection() throws SQLException {
        Properties p = loadProperties();
        String url = value("TESTFORGE_DB_URL","db.url",DEFAULT_URL,p);
        String user = value("TESTFORGE_DB_USER","db.user","testforge_app",p);
        String password = value("TESTFORGE_DB_PASSWORD","db.password","",p);
        return DriverManager.getConnection(url,user,password);
    }

    private static Properties loadProperties() {
        Properties p = new Properties();
        Path file = Path.of(System.getProperty("user.home"),".testforge","config.properties");
        if (Files.isRegularFile(file)) {
            try (var in = Files.newInputStream(file)) { p.load(in); }
            catch (IOException e) { throw new IllegalStateException("Cannot read " + file,e); }
        }
        return p;
    }

    private static String value(String env,String key,String fallback,Properties p) {
        String v = System.getenv(env);
        if (v != null && !v.isBlank()) return v.trim();
        v = p.getProperty(key);
        return v == null || v.isBlank() ? fallback : v.trim();
    }
}
