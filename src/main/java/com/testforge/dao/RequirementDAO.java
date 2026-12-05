package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import com.testforge.model.Requirement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class RequirementDAO {
    public List<Requirement> list(long projectId)throws SQLException{
        List<Requirement> rows=new ArrayList<>();
        String sql="SELECT requirement_id,project_id,requirement_key,title,description,priority,requirement_status FROM requirements WHERE project_id=? ORDER BY created_at DESC";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,projectId);
            try(ResultSet rs=ps.executeQuery()){while(rs.next())rows.add(new Requirement(rs.getLong("requirement_id"),
                rs.getLong("project_id"),rs.getString("requirement_key"),rs.getString("title"),
                rs.getString("description"),rs.getString("priority"),rs.getString("requirement_status")));}
        }
        return rows;
    }
    public long projectIdForRequirement(long requirementId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT project_id FROM requirements WHERE requirement_id=?")){
            ps.setLong(1,requirementId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new SQLException("Requirement not found.");return rs.getLong(1);}
        }
    }
    public long create(long projectId,String key,String title,String description,String priority,long creator)throws SQLException{
        String sql="INSERT INTO requirements(project_id,requirement_key,title,description,priority,created_by) VALUES(?,?,?,?,?,?)";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setLong(1,projectId);ps.setString(2,key);ps.setString(3,title);ps.setString(4,description);
            ps.setString(5,priority);ps.setLong(6,creator);ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("Requirement ID was not returned.");return rs.getLong(1);}
        }
    }
}
