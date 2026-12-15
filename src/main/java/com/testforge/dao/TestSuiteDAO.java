package com.testforge.dao;

import com.testforge.config.DatabaseConfig;
import com.testforge.model.TestSuite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class TestSuiteDAO {
    public List<TestSuite> list(long projectId) throws SQLException {
        List<TestSuite> rows = new ArrayList<>();
        String sql = "SELECT suite_id, project_id, name, description FROM test_suites "
                   + "WHERE project_id=? ORDER BY name";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new TestSuite(rs.getLong("suite_id"), rs.getLong("project_id"),
                            rs.getString("name"), rs.getString("description")));
                }
            }
        }
        return rows;
    }

    public long create(long projectId, String name, String description) throws SQLException {
        String sql = "INSERT INTO test_suites(project_id, name, description) VALUES(?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, projectId);
            ps.setString(2, name);
            ps.setString(3, description);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Test suite ID was not returned.");
                return keys.getLong(1);
            }
        }
    }

    public long projectIdForSuite(long suiteId) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT project_id FROM test_suites WHERE suite_id=?")) {
            ps.setLong(1, suiteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Test suite not found.");
                return rs.getLong(1);
            }
        }
    }
}