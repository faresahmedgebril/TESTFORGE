package com.testforge.dao;
import com.testforge.config.DatabaseConfig;
import com.testforge.model.UserAccount;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class UserDAO {
    public long countUsers() throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();Statement s=c.createStatement();ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM users")){
            rs.next();return rs.getLong(1);
        }
    }
    public Optional<UserAccount> findByEmail(String email)throws SQLException{
        String sql="SELECT user_id,full_name,email,password_hash,global_role,account_status FROM users WHERE email=?";
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,email);try(ResultSet rs=ps.executeQuery()){
                if(!rs.next())return Optional.empty();
                return Optional.of(new UserAccount(rs.getLong("user_id"),rs.getString("full_name"),rs.getString("email"),
                    rs.getString("password_hash"),rs.getString("global_role"),rs.getString("account_status")));
            }
        }
    }
    public long createFirstAdmin(String fullName,String email,String passwordHash)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection()){
            c.setAutoCommit(false);
            try{
                try(Statement s=c.createStatement();ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM users")){
                    rs.next();if(rs.getLong(1)>0)throw new SQLException("The first administrator has already been created.");
                }
                long id=insert(c,fullName,email,passwordHash,"ADMIN");
                c.commit();return id;
            }catch(SQLException e){c.rollback();throw e;}
        }
    }
    public long createUser(String fullName,String email,String passwordHash,String globalRole)throws SQLException{
        try(Connection c=DatabaseConfig.getConnection()){
            return insert(c,fullName,email,passwordHash,globalRole);
        }
    }
    public List<UserAccount> listUsers()throws SQLException{
        List<UserAccount> rows=new ArrayList<>();
        String sql="SELECT user_id,full_name,email,password_hash,global_role,account_status FROM users ORDER BY full_name";
        try(Connection c=DatabaseConfig.getConnection();Statement s=c.createStatement();ResultSet rs=s.executeQuery(sql)){
            while(rs.next())rows.add(new UserAccount(rs.getLong("user_id"),rs.getString("full_name"),rs.getString("email"),
                rs.getString("password_hash"),rs.getString("global_role"),rs.getString("account_status")));
        }return rows;
    }
    private long insert(Connection c,String fullName,String email,String hash,String role)throws SQLException{
        String sql="INSERT INTO users(full_name,email,password_hash,global_role,account_status) VALUES(?,?,?,?, 'ACTIVE')";
        try(PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,fullName);ps.setString(2,email);ps.setString(3,hash);ps.setString(4,role);
            ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("User ID was not returned.");return rs.getLong(1);}
        }
    }
}
