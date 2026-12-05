package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class AuditDAO {
    public void log(long actorId,long projectId,String entityType,long entityId,String action)throws SQLException{
        String sql="INSERT INTO audit_logs(actor_id,project_id,entity_type,entity_id,action) VALUES(?,?,?,?,?)";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,actorId);
            if(projectId>0)ps.setLong(2,projectId);else ps.setNull(2,java.sql.Types.BIGINT);
            ps.setString(3,entityType);ps.setLong(4,entityId);ps.setString(5,action);ps.executeUpdate();
        }
    }
}
