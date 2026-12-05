package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import com.testforge.model.Defect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class DefectDAO {
    public List<Defect> list(long projectId)throws SQLException{
        List<Defect> rows=new ArrayList<>();
        String sql="SELECT defect_id,project_id,defect_key,title,severity,priority,defect_status,actual_result FROM defects WHERE project_id=? ORDER BY created_at DESC";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,projectId);try(ResultSet rs=ps.executeQuery()){while(rs.next())rows.add(new Defect(
                rs.getLong("defect_id"),rs.getLong("project_id"),rs.getString("defect_key"),rs.getString("title"),
                rs.getString("severity"),rs.getString("priority"),rs.getString("defect_status"),rs.getString("actual_result")));}
        }return rows;
    }
    public long create(long projectId,String key,long sourceRunCaseId,String title,String description,String steps,
                       String expected,String actual,String severity,String priority,String environment,long reporter)throws SQLException{
        String sql="INSERT INTO defects(project_id,defect_key,source_run_case_id,title,description,steps_to_reproduce,expected_result,actual_result,severity,priority,environment,reported_by) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setLong(1,projectId);ps.setString(2,key);
            if(sourceRunCaseId>0)ps.setLong(3,sourceRunCaseId);else ps.setNull(3,Types.BIGINT);
            ps.setString(4,title);ps.setString(5,description);ps.setString(6,steps);ps.setString(7,expected);
            ps.setString(8,actual);ps.setString(9,severity);ps.setString(10,priority);ps.setString(11,environment);
            ps.setLong(12,reporter);ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("Defect ID was not returned.");return rs.getLong(1);}
        }
    }
    public void updateStatus(long defectId,String status)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "UPDATE defects SET defect_status=? WHERE defect_id=?")){
            ps.setString(1,status);ps.setLong(2,defectId);
            if(ps.executeUpdate()!=1)throw new SQLException("Defect not found.");
        }
    }
    public long projectIdForDefect(long defectId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT project_id FROM defects WHERE defect_id=?")){
            ps.setLong(1,defectId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new SQLException("Defect not found.");return rs.getLong(1);}
        }
    }
    public String currentStatus(long defectId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT defect_status FROM defects WHERE defect_id=?")){
            ps.setLong(1,defectId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new SQLException("Defect not found.");return rs.getString(1);}
        }
    }
    public void addComment(long defectId,long authorId,String comment)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "INSERT INTO defect_comments(defect_id,author_id,comment_text) VALUES(?,?,?)")){
            ps.setLong(1,defectId);ps.setLong(2,authorId);ps.setString(3,comment);ps.executeUpdate();
        }
    }
}
