package com.testforge.dao;

import com.testforge.config.DatabaseConfig;
import com.testforge.model.UserAccount;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class UserDAO {
    public long countUsers() throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            result.next();
            return result.getLong(1);
        }
    }

    public Optional<UserAccount> findByEmail(String email) throws SQLException {
        String sql = """
            SELECT user_id, full_name, email, password_hash, global_role, account_status
            FROM users WHERE email = ?
            """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.of(map(result));
            }
        }
    }

    public Optional<String> findPasswordHash(long userId) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE user_id = ? AND account_status = 'ACTIVE'";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(result.getString(1)) : Optional.empty();
            }
        }
    }

    public void updatePasswordHash(long userId, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setLong(2, userId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("The account could not be updated.");
            }
        }
    }

    public long createFirstAdmin(String fullName, String email, String passwordHash) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (Statement statement = connection.createStatement();
                     ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users")) {
                    result.next();
                    if (result.getLong(1) > 0) {
                        throw new SQLException("The first administrator has already been created.");
                    }
                }
                long id = insert(connection, fullName, email, passwordHash, "ADMIN");
                connection.commit();
                return id;
            } catch (SQLException error) {
                connection.rollback();
                throw error;
            }
        }
    }

    public long createUser(String fullName, String email, String passwordHash,
                           String globalRole) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            return insert(connection, fullName, email, passwordHash, globalRole);
        }
    }

    public List<UserAccount> listUsers() throws SQLException {
        List<UserAccount> rows = new ArrayList<>();
        String sql = """
            SELECT user_id, full_name, email, password_hash, global_role, account_status
            FROM users ORDER BY full_name
            """;
        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) rows.add(map(result));
        }
        return rows;
    }

    private long insert(Connection connection, String fullName, String email,
                        String hash, String role) throws SQLException {
        String sql = """
            INSERT INTO users(full_name, email, password_hash, global_role, account_status)
            VALUES (?, ?, ?, ?, 'ACTIVE')
            """;
        try (PreparedStatement statement =
                 connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, hash);
            statement.setString(4, role);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("User ID was not returned.");
                return keys.getLong(1);
            }
        }
    }

    private UserAccount map(ResultSet result) throws SQLException {
        return new UserAccount(
            result.getLong("user_id"),
            result.getString("full_name"),
            result.getString("email"),
            result.getString("password_hash"),
            result.getString("global_role"),
            result.getString("account_status")
        );
    }
}
