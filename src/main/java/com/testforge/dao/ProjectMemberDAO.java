package com.testforge.dao;

import com.testforge.config.DatabaseConfig;
import com.testforge.model.ProjectMember;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class ProjectMemberDAO {
    public List<ProjectMember> list(long projectId) throws SQLException {
        String sql = """
            SELECT u.user_id, u.full_name, u.email, pm.project_role, pm.joined_at
            FROM project_members pm
            JOIN users u ON u.user_id = pm.user_id
            WHERE pm.project_id = ?
            ORDER BY
                CASE pm.project_role
                    WHEN 'PROJECT_MANAGER' THEN 1
                    WHEN 'TESTER' THEN 2
                    ELSE 3
                END,
                u.full_name
            """;

        List<ProjectMember> members = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Timestamp joined = result.getTimestamp("joined_at");
                    members.add(new ProjectMember(
                        result.getLong("user_id"),
                        result.getString("full_name"),
                        result.getString("email"),
                        result.getString("project_role"),
                        joined == null ? "" : joined.toLocalDateTime().toString().replace('T', ' ')
                    ));
                }
            }
        }
        return members;
    }
}
