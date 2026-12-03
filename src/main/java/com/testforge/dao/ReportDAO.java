package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import com.testforge.model.ProjectSummary;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class ReportDAO {
    public ProjectSummary summary(long projectId)throws SQLException{
        String sql="SELECT total_run_cases,passed,failed,blocked,not_run,pass_rate FROM vw_project_execution_summary WHERE project_id=?";
        long total=0,passed=0,failed=0,blocked=0,notRun=0;double rate=0;
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,projectId);try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){total=rs.getLong("total_run_cases");passed=rs.getLong("passed");failed=rs.getLong("failed");
                    blocked=rs.getLong("blocked");notRun=rs.getLong("not_run");rate=rs.getDouble("pass_rate");}
            }
        }
        long open=0;
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT COALESCE(SUM(open_count),0) FROM vw_open_defects_by_severity WHERE project_id=?")){
            ps.setLong(1,projectId);try(ResultSet rs=ps.executeQuery()){rs.next();open=rs.getLong(1);}
        }
        return new ProjectSummary(total,passed,failed,blocked,notRun,open,rate);
    }
}
