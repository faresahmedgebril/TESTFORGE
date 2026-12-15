package com.testforge.dao;

import com.testforge.config.DatabaseConfig;
import com.testforge.model.TestSuite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class TestSuiteDAO {
    public List<TestSuite> list(long projectId) throws SQLException {
        String sql = """
            SELECT s.suite_id, s.project_id, s.name, s.description,
                   COUNT(tc.test_case_id) AS test_case_count
            FROM test_suites s
            LEFT JOIN test_cases tc ON tc.suite_id = s.suite_id
            WHERE s.project_id = ?
            GROUP BY s.suite_id, s.project_id, s.name, s.description
            ORDER BY s.name
            """;

        List<TestSuite> suites = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    suites.add(new TestSuite(
                        result.getLong("suite_id"),
                        result.getLong("project_id"),
                        result.getString("name"),
                        result.getString("description"),
                        result.getLong("test_case_count")
                    ));
                }
            }
        }
        return suites;
    }

    public long create(long projectId, String name, String description) throws SQLException {
        String sql = """
            INSERT INTO test_suites(project_id, name, description)
            VALUES (?, ?, ?)
            """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, projectId);
            statement.setString(2, name);
            statement.setString(3, description);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Test suite ID was not returned.");
                }
                return keys.getLong(1);
            }
        }
    }

    public boolean belongsToProject(long suiteId, long projectId) throws SQLException {
        String sql = "SELECT 1 FROM test_suites WHERE suite_id = ? AND project_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, suiteId);
            statement.setLong(2, projectId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}
