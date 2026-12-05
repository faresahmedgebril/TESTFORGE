package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import com.testforge.model.RunCase;
import com.testforge.model.TestRun;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class TestRunDAO {
    public List<TestRun> list(long projectId)throws SQLException{
        List<TestRun> rows=new ArrayList<>();
        String sql="SELECT test_run_id,project_id,run_code,name,environment,build_version,run_status FROM test_runs WHERE project_id=? ORDER BY created_at DESC";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,projectId);try(ResultSet rs=ps.executeQuery()){while(rs.next())rows.add(map(rs));}
        }return rows;
    }
    public long create(long projectId,String code,String name,String environment,String build,long actor)throws SQLException{
        String sql="INSERT INTO test_runs(project_id,run_code,name,environment,build_version,started_by,planned_at) VALUES(?,?,?,?,?,?,CURRENT_TIMESTAMP)";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setLong(1,projectId);ps.setString(2,code);ps.setString(3,name);ps.setString(4,environment);
            ps.setString(5,build);ps.setLong(6,actor);ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("Test run ID was not returned.");return rs.getLong(1);}
        }
    }
    public long projectIdForRun(long runId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT project_id FROM test_runs WHERE test_run_id=?")){
            ps.setLong(1,runId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new SQLException("Test run not found.");return rs.getLong(1);}
        }
    }
    public long addCase(long runId,long caseId)throws SQLException{
        String sql="INSERT INTO test_run_cases(test_run_id,test_case_id) VALUES(?,?)";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setLong(1,runId);ps.setLong(2,caseId);ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("Run case ID was not returned.");return rs.getLong(1);}
        }
    }
    public List<RunCase> listCases(long runId)throws SQLException{
        List<RunCase> rows=new ArrayList<>();
        String sql="SELECT rc.run_case_id,rc.test_run_id,rc.test_case_id,tc.case_key,tc.title,rc.result,rc.actual_result " +
            "FROM test_run_cases rc JOIN test_cases tc ON tc.test_case_id=rc.test_case_id WHERE rc.test_run_id=? ORDER BY rc.run_case_id";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,runId);try(ResultSet rs=ps.executeQuery()){while(rs.next())rows.add(new RunCase(
                rs.getLong("run_case_id"),rs.getLong("test_run_id"),rs.getLong("test_case_id"),
                rs.getString("case_key"),rs.getString("title"),rs.getString("result"),rs.getString("actual_result")));}
        }return rows;
    }
    public long projectIdForRunCase(long runCaseId)throws SQLException{
        String sql="SELECT tr.project_id FROM test_run_cases rc JOIN test_runs tr ON tr.test_run_id=rc.test_run_id WHERE rc.run_case_id=?";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setLong(1,runCaseId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new SQLException("Run case not found.");return rs.getLong(1);}}
    }
    public String resultForRunCase(long runCaseId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT result FROM test_run_cases WHERE run_case_id=?")){ps.setLong(1,runCaseId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new SQLException("Run case not found.");return rs.getString(1);}}
    }
    public void recordResult(long runCaseId,long runId,String result,String actual,String notes,long executor)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection()){
            c.setAutoCommit(false);
            try{
                String update="UPDATE test_run_cases SET result=?,actual_result=?,execution_notes=?,executed_by=?,executed_at=CURRENT_TIMESTAMP WHERE run_case_id=? AND test_run_id=?";
                try(PreparedStatement ps=c.prepareStatement(update)){
                    ps.setString(1,result);ps.setString(2,actual);ps.setString(3,notes);ps.setLong(4,executor);
                    ps.setLong(5,runCaseId);ps.setLong(6,runId);
                    if(ps.executeUpdate()!=1)throw new SQLException("Run case not found in the selected run.");
                }
                try(PreparedStatement ps=c.prepareStatement(
                    "UPDATE test_runs SET run_status='IN_PROGRESS',started_at=COALESCE(started_at,CURRENT_TIMESTAMP) WHERE test_run_id=?")){
                    ps.setLong(1,runId);ps.executeUpdate();
                }
                try(PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM test_run_cases WHERE test_run_id=? AND result='NOT_RUN'")){
                    ps.setLong(1,runId);try(ResultSet rs=ps.executeQuery()){
                        rs.next();if(rs.getLong(1)==0){
                            try(PreparedStatement done=c.prepareStatement("UPDATE test_runs SET run_status='COMPLETED',completed_at=CURRENT_TIMESTAMP WHERE test_run_id=?")){
                                done.setLong(1,runId);done.executeUpdate();
                            }
                        }
                    }
                }
                c.commit();
            }catch(SQLException e){c.rollback();throw e;}
        }
    }
    private TestRun map(ResultSet rs)throws SQLException{
        return new TestRun(rs.getLong("test_run_id"),rs.getLong("project_id"),rs.getString("run_code"),
            rs.getString("name"),rs.getString("environment"),rs.getString("build_version"),rs.getString("run_status"));
    }
}
