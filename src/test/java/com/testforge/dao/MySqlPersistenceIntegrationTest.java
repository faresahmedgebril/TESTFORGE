package com.testforge.dao;

import com.testforge.config.DatabaseConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.CallableStatement;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MySqlPersistenceIntegrationTest {
    @Test
    void persistsTraceableTestingWorkflowAndReportsIt() throws Exception {
        Assumptions.assumeTrue(System.getenv("TESTFORGE_DB_URL") != null,
            "Configure TESTFORGE_DB_URL to run the MySQL integration test.");

        String suffix=UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase();
        try(Connection c=DatabaseConfig.getConnection()){
            long userId=generated(c,
                "INSERT INTO users(full_name,email,password_hash,global_role) VALUES(?,?,?,'ADMIN')",
                ps->{ps.setString(1,"CI Test User");ps.setString(2,"ci-"+suffix+"@testforge.local");ps.setString(3,"ci-only-hash");});

            long projectId=generated(c,
                "INSERT INTO projects(project_key,name,description,created_by) VALUES(?,?,?,?)",
                ps->{ps.setString(1,"IT"+suffix);ps.setString(2,"CI Integration Project");ps.setString(3,"Disposable test record");ps.setLong(4,userId);});

            execute(c,"INSERT INTO project_members(project_id,user_id,project_role) VALUES(?,?,'PROJECT_MANAGER')",
                ps->{ps.setLong(1,projectId);ps.setLong(2,userId);});

            long requirementId=generated(c,
                "INSERT INTO requirements(project_id,requirement_key,title,description,priority,created_by) VALUES(?,?,?,?,?,?)",
                ps->{ps.setLong(1,projectId);ps.setString(2,"REQ-"+suffix);ps.setString(3,"Login validation");
                    ps.setString(4,"The application rejects invalid credentials.");ps.setString(5,"HIGH");ps.setLong(6,userId);});

            long suiteId=generated(c,
                "INSERT INTO test_suites(project_id,name,description) VALUES(?,'General','Integration suite')",
                ps->ps.setLong(1,projectId));

            long testCaseId=generated(c,
                "INSERT INTO test_cases(project_id,suite_id,case_key,title,preconditions,expected_result,priority,case_status,created_by) VALUES(?,?,?,?,?,?,?,?,?)",
                ps->{ps.setLong(1,projectId);ps.setLong(2,suiteId);ps.setString(3,"TC-"+suffix);
                    ps.setString(4,"Reject invalid password");ps.setString(5,"User account exists.");
                    ps.setString(6,"An authentication error is shown.");ps.setString(7,"CRITICAL");
                    ps.setString(8,"READY");ps.setLong(9,userId);});

            execute(c,"INSERT INTO test_case_steps(test_case_id,step_order,step_action,test_data,expected_step_result) VALUES(?,1,?,?,?)",
                ps->{ps.setLong(1,testCaseId);ps.setString(2,"Submit an incorrect password");
                    ps.setString(3,"wrong-password");ps.setString(4,"Authentication is rejected.");});

            execute(c,"INSERT INTO requirement_test_cases(requirement_id,test_case_id) VALUES(?,?)",
                ps->{ps.setLong(1,requirementId);ps.setLong(2,testCaseId);});

            long runId=generated(c,
                "INSERT INTO test_runs(project_id,run_code,name,environment,build_version,started_by) VALUES(?,?,?,?,?,?)",
                ps->{ps.setLong(1,projectId);ps.setString(2,"RUN-"+suffix);ps.setString(3,"Login smoke test");
                    ps.setString(4,"CI");ps.setString(5,"1.0-ci");ps.setLong(6,userId);});

            long runCaseId=generated(c,
                "INSERT INTO test_run_cases(test_run_id,test_case_id,executed_by,result,actual_result,execution_notes,executed_at) VALUES(?,?,?,'FAIL',?,?,CURRENT_TIMESTAMP)",
                ps->{ps.setLong(1,runId);ps.setLong(2,testCaseId);ps.setLong(3,userId);
                    ps.setString(4,"The page accepted the invalid password.");ps.setString(5,"Acceptance criteria not met.");});

            long defectId=generated(c,
                "INSERT INTO defects(project_id,defect_key,source_run_case_id,title,description,steps_to_reproduce,expected_result,actual_result,severity,priority,environment,reported_by) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",
                ps->{ps.setLong(1,projectId);ps.setString(2,"BUG-"+suffix);ps.setLong(3,runCaseId);
                    ps.setString(4,"Invalid password is accepted");ps.setString(5,"Authentication validation failed.");
                    ps.setString(6,"1. Open login. 2. Enter an invalid password. 3. Submit.");
                    ps.setString(7,"The login attempt is rejected.");ps.setString(8,"The session is created.");
                    ps.setString(9,"HIGH");ps.setString(10,"HIGH");ps.setString(11,"CI");ps.setLong(12,userId);});

            execute(c,"INSERT INTO defect_comments(defect_id,author_id,comment_text) VALUES(?,?,?)",
                ps->{ps.setLong(1,defectId);ps.setLong(2,userId);ps.setString(3,"Reproduced in CI data fixture.");});

            execute(c,"INSERT INTO audit_logs(actor_id,project_id,entity_type,entity_id,action) VALUES(?,?,'DEFECT',?,'CREATE')",
                ps->{ps.setLong(1,userId);ps.setLong(2,projectId);ps.setLong(3,defectId);});

            try(PreparedStatement ps=c.prepareStatement(
                "SELECT total_run_cases,passed,failed,blocked,not_run,pass_rate FROM vw_project_execution_summary WHERE project_id=?")){
                ps.setLong(1,projectId);
                try(ResultSet rs=ps.executeQuery()){
                    assertTrue(rs.next());assertEquals(1,rs.getLong("total_run_cases"));
                    assertEquals(0,rs.getLong("passed"));assertEquals(1,rs.getLong("failed"));
                    assertEquals(0,rs.getLong("blocked"));assertEquals(0,rs.getLong("not_run"));
                    assertEquals(0.0,rs.getDouble("pass_rate"),0.001);
                }
            }

            try(PreparedStatement ps=c.prepareStatement(
                "SELECT SUM(open_count) FROM vw_open_defects_by_severity WHERE project_id=?")){
                ps.setLong(1,projectId);
                try(ResultSet rs=ps.executeQuery()){assertTrue(rs.next());assertEquals(1,rs.getLong(1));}
            }

            try(CallableStatement call=c.prepareCall("{CALL sp_project_execution_summary(?)}")){
                call.setLong(1,projectId);
                try(ResultSet rs=call.executeQuery()){assertTrue(rs.next());assertEquals(1,rs.getLong("failed"));}
            }

            try(PreparedStatement ps=c.prepareStatement(
                "SELECT COUNT(*) FROM defect_comments WHERE defect_id=?")){
                ps.setLong(1,defectId);try(ResultSet rs=ps.executeQuery()){assertTrue(rs.next());assertEquals(1,rs.getLong(1));}
            }
        }
    }

    private long generated(Connection c,String sql,Binder binder)throws SQLException{
        try(PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            binder.bind(ps);assertEquals(1,ps.executeUpdate());
            try(ResultSet keys=ps.getGeneratedKeys()){
                if(!keys.next())throw new SQLException("MySQL did not return the generated key.");
                return keys.getLong(1);
            }
        }
    }

    private void execute(Connection c,String sql,Binder binder)throws SQLException{
        try(PreparedStatement ps=c.prepareStatement(sql)){binder.bind(ps);assertEquals(1,ps.executeUpdate());}
    }

    @FunctionalInterface private interface Binder { void bind(PreparedStatement ps)throws SQLException; }
}
