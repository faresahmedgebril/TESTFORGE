package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import com.testforge.model.TestCase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class TestCaseDAO {
    public List<TestCase> list(long projectId)throws SQLException{
        List<TestCase> rows=new ArrayList<>();
        String sql="SELECT test_case_id,project_id,case_key,title,priority,case_status,expected_result FROM test_cases WHERE project_id=? ORDER BY created_at DESC";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,projectId);
            try(ResultSet rs=ps.executeQuery()){while(rs.next())rows.add(map(rs));}
        }return rows;
    }
    public Optional<TestCase> findById(long id)throws SQLException{
        String sql="SELECT test_case_id,project_id,case_key,title,priority,case_status,expected_result FROM test_cases WHERE test_case_id=?";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,id);try(ResultSet rs=ps.executeQuery()){return rs.next()?Optional.of(map(rs)):Optional.empty();}
        }
    }
    public long create(long projectId, String key, String title, String preconditions, String expected,
                       String priority, String stepAction, String testData, long suiteId,
                       long requirementId, long creator) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement suiteCheck = c.prepareStatement(
                        "SELECT project_id FROM test_suites WHERE suite_id=?")) {
                    suiteCheck.setLong(1, suiteId);
                    try (ResultSet rs = suiteCheck.executeQuery()) {
                        if (!rs.next() || rs.getLong(1) != projectId) {
                            throw new SQLException("The selected test suite does not belong to this project.");
                        }
                    }
                }

                long id;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO test_cases(project_id,suite_id,case_key,title,preconditions,expected_result,priority,case_status,created_by) "
                      + "VALUES(?,?,?,?,?,?,?,'READY',?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, projectId);
                    ps.setLong(2, suiteId);
                    ps.setString(3, key);
                    ps.setString(4, title);
                    ps.setString(5, preconditions);
                    ps.setString(6, expected);
                    ps.setString(7, priority);
                    ps.setLong(8, creator);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Test case ID was not returned.");
                        id = keys.getLong(1);
                    }
                }

                if (stepAction != null && !stepAction.isBlank()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO test_case_steps(test_case_id,step_order,step_action,test_data,expected_step_result) "
                          + "VALUES(?,1,?,?,?)")) {
                        ps.setLong(1, id);
                        ps.setString(2, stepAction);
                        ps.setString(3, testData);
                        ps.setString(4, expected);
                        ps.executeUpdate();
                    }
                }
                if (requirementId > 0) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO requirement_test_cases(requirement_id,test_case_id) VALUES(?,?)")) {
                        ps.setLong(1, requirementId);
                        ps.setLong(2, id);
                        ps.executeUpdate();
                    }
                }
                c.commit();
                return id;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public long projectIdForCase(long caseId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT project_id FROM test_cases WHERE test_case_id=?")){
            ps.setLong(1,caseId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new SQLException("Test case not found.");return rs.getLong(1);}
        }
    }
    private TestCase map(ResultSet rs)throws SQLException{
        return new TestCase(rs.getLong("test_case_id"),rs.getLong("project_id"),rs.getString("case_key"),
            rs.getString("title"),rs.getString("priority"),rs.getString("case_status"),rs.getString("expected_result"));
    }
}
