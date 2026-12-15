package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import com.testforge.model.Project;
import com.testforge.model.ProjectMember;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ProjectDAO {
    public List<Project> listForUser(long userId,boolean admin)throws SQLException{
        String sql="SELECT DISTINCT p.project_id,p.project_key,p.name,p.description,p.project_status FROM projects p " +
            "LEFT JOIN project_members pm ON pm.project_id=p.project_id WHERE (?=1 OR pm.user_id=?) ORDER BY p.updated_at DESC";
        List<Project> rows=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setBoolean(1,admin);ps.setLong(2,userId);try(ResultSet rs=ps.executeQuery()){while(rs.next())rows.add(map(rs));}
        }return rows;
    }
    public long create(String key,String name,String description,long creatorId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection()){
            c.setAutoCommit(false);
            try{
                long id;
                try(PreparedStatement ps=c.prepareStatement("INSERT INTO projects(project_key,name,description,created_by) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                    ps.setString(1,key);ps.setString(2,name);ps.setString(3,description);ps.setLong(4,creatorId);ps.executeUpdate();
                    try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("Project ID was not returned.");id=rs.getLong(1);}
                }
                addMember(c,id,creatorId,"PROJECT_MANAGER");c.commit();return id;
            }catch(SQLException e){c.rollback();throw e;}
        }
    }
    public void addMember(long projectId,long userId,String role)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection()){addMember(c,projectId,userId,role);}
    }
    private void addMember(Connection c,long projectId,long userId,String role)throws SQLException{
        String sql="INSERT INTO project_members(project_id,user_id,project_role) VALUES(?,?,?) " +
            "ON DUPLICATE KEY UPDATE project_role=VALUES(project_role)";
        try(PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,projectId);ps.setLong(2,userId);ps.setString(3,role);ps.executeUpdate();
        }
    }
    public Optional<String> roleForUser(long projectId,long userId)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT project_role FROM project_members WHERE project_id=? AND user_id=?")){
            ps.setLong(1,projectId);ps.setLong(2,userId);try(ResultSet rs=ps.executeQuery()){
                return rs.next()?Optional.of(rs.getString(1)):Optional.empty();
            }
        }
    }
    public List<ProjectMember> listMembers(long projectId) throws SQLException {
        List<ProjectMember> rows = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, u.email, pm.project_role "
                   + "FROM project_members pm JOIN users u ON u.user_id=pm.user_id "
                   + "WHERE pm.project_id=? ORDER BY u.full_name";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ProjectMember(rs.getLong("user_id"), rs.getString("full_name"),
                            rs.getString("email"), rs.getString("project_role")));
                }
            }
        }
        return rows;
    }

    private Project map(ResultSet rs)throws SQLException{
        return new Project(rs.getLong("project_id"),rs.getString("project_key"),rs.getString("name"),
            rs.getString("description"),rs.getString("project_status"));
    }
}
