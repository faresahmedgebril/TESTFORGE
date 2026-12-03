package com.testforge.api.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@Testcontainers(disabledWithoutDocker = true)
class FlywayMySqlMigrationTest {

    @Container
    private static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("testforge")
            .withUsername("testforge")
            .withPassword("testforge-password");

    @Test
    void appliesAllMigrationsAndCreatesExpectedCoreSchema() throws Exception {
        var migrationResult = Flyway.configure()
                .dataSource(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword())
                .locations("classpath:db/migration")
                .load()
                .migrate();

        assertEquals(2, migrationResult.migrationsExecuted());

        try (Connection connection = DriverManager.getConnection(
                MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
             Statement statement = connection.createStatement()) {

            assertEquals(19, count(statement,
                    "SELECT COUNT(*) FROM information_schema.tables "
                            + "WHERE table_schema = DATABASE()"));

            assertEquals(4, count(statement, "SELECT COUNT(*) FROM roles"));

            assertEquals(1, count(statement,
                    "SELECT COUNT(*) FROM information_schema.table_constraints "
                            + "WHERE table_schema = DATABASE() "
                            + "AND table_name = 'test_executions' "
                            + "AND constraint_name = 'fk_executions_run_case' "
                            + "AND constraint_type = 'FOREIGN KEY'"));

            assertEquals(1, count(statement,
                    "SELECT COUNT(*) FROM information_schema.statistics "
                            + "WHERE table_schema = DATABASE() "
                            + "AND table_name = 'test_executions' "
                            + "AND index_name = 'uq_execution_attempt'"));

            assertTrue(migrationResult.success);
        }
    }

    private int count(Statement statement, String sql) throws Exception {
        try (ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new IllegalStateException("Count query returned no row");
            }
            return resultSet.getInt(1);
        }
    }
}
