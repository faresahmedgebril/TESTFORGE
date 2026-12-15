package com.testforge.dao;

import com.testforge.config.DatabaseConfig;
import com.testforge.model.TestCase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class TestCaseDAO {
    public List<TestCase> list(long projectId) throws SQLException {
        List<TestCase> rows = new ArrayList<>();
        String sql = """
            SELECT test_case_id, project_id, case_key, title, priority, case_status, expected_result
            FROM test_cases
            WHERE project_id = ?
            ORDER BY created_at DESC
            """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) rows.add(map(result));
            }
        }
        return rows;
    }

    public Optional<TestCase> findById(long id) throws SQLException {
        String sql = """
            SELECT test_case_id, project_id, case_key, title, priority, case_status, expected_result
            FROM test_cases WHERE test_case_id = ?
            """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    // Compatibility overload: new cases go to the project's General suite.
    public long create(long projectId, String key, String title, String preconditions, String expected,
                       String priority, String stepAction, String testData, long requirementId,
                       long creator) throws SQLException {
        return create(projectId, 0, key, title, preconditions, expected, priority,
            stepAction, testData, requirementId, creator);
    }

    public long create(long projectId, long requestedSuiteId, String key, String title,
                       String preconditions, String expected, String priority,
                       String stepAction, String testData, long requirementId,
                       long creator) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long suiteId = requestedSuiteId > 0
                    ? validateSuite(connection, requestedSuiteId, projectId)
                    : findOrCreateGeneralSuite(connection, projectId);

                long id;
                String insertCase = """
                    INSERT INTO test_cases(
                        project_id, suite_id, case_key, title, preconditions,
                        expected_result, priority, case_status, created_by
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, 'READY', ?)
                    """;
                try (PreparedStatement statement =
                         connection.prepareStatement(insertCase, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setLong(1, projectId);
                    statement.setLong(2, suiteId);
                    statement.setString(3, key);
                    statement.setString(4, title);
                    statement.setString(5, preconditions);
                    statement.setString(6, expected);
                    statement.setString(7, priority);
                    statement.setLong(8, creator);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Test case ID was not returned.");
                        id = keys.getLong(1);
                    }
                }

                if (stepAction != null && !stepAction.isBlank()) {
                    String insertStep = """
                        INSERT INTO test_case_steps(
                            test_case_id, step_order, step_action, test_data, expected_step_result
                        ) VALUES (?, 1, ?, ?, ?)
                        """;
                    try (PreparedStatement statement = connection.prepareStatement(insertStep)) {
                        statement.setLong(1, id);
                        statement.setString(2, stepAction);
                        statement.setString(3, testData);
                        statement.setString(4, expected);
                        statement.executeUpdate();
                    }
                }

                if (requirementId > 0) {
                    try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO requirement_test_cases(requirement_id, test_case_id) VALUES (?, ?)")) {
                        statement.setLong(1, requirementId);
                        statement.setLong(2, id);
                        statement.executeUpdate();
                    }
                }

                connection.commit();
                return id;
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        }
    }

    public long projectIdForCase(long caseId) throws SQLException {
        String sql = "SELECT project_id FROM test_cases WHERE test_case_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, caseId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Test case not found.");
                return result.getLong(1);
            }
        }
    }

    private long validateSuite(Connection connection, long suiteId, long projectId) throws SQLException {
        String sql = "SELECT suite_id FROM test_suites WHERE suite_id = ? AND project_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, suiteId);
            statement.setLong(2, projectId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Select a test suite from the same project.");
                }
                return result.getLong(1);
            }
        }
    }

    private long findOrCreateGeneralSuite(Connection connection, long projectId) throws SQLException {
        String query = "SELECT suite_id FROM test_suites WHERE project_id = ? AND name = 'General'";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, projectId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) return result.getLong(1);
            }
        }

        String insert = """
            INSERT INTO test_suites(project_id, name, description)
            VALUES (?, 'General', 'Default test suite')
            """;
        try (PreparedStatement statement =
                 connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, projectId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Default suite ID was not returned.");
                return keys.getLong(1);
            }
        }
    }

    private TestCase map(ResultSet result) throws SQLException {
        return new TestCase(
            result.getLong("test_case_id"),
            result.getLong("project_id"),
            result.getString("case_key"),
            result.getString("title"),
            result.getString("priority"),
            result.getString("case_status"),
            result.getString("expected_result")
        );
    }
}
