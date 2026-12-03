package com.testforge.service;
import com.testforge.dao.UserDAO;
import com.testforge.model.SessionUser;
import com.testforge.model.UserAccount;
import com.testforge.util.PasswordHasher;
import java.sql.SQLException;
import java.util.Optional;

public final class AuthService {
    private final UserDAO users=new UserDAO();
    public boolean needsBootstrap()throws SQLException{return users.countUsers()==0;}
    public void createFirstAdmin(String fullName,String email,char[] password)throws SQLException{
        requireText(fullName,"Full name");requireEmail(email);
        try{users.createFirstAdmin(fullName.trim(),email.trim().toLowerCase(),PasswordHasher.hash(password));}
        finally{java.util.Arrays.fill(password, (char) 0);}
    }
    public Optional<SessionUser> login(String email,char[] password)throws SQLException{
        if(password==null)return Optional.empty();
        try{
            if(email==null||email.isBlank())return Optional.empty();
            Optional<UserAccount> found=users.findByEmail(email.trim().toLowerCase());
            if(found.isEmpty())return Optional.empty();
            UserAccount account=found.get();
            if(!"ACTIVE".equals(account.accountStatus())||!PasswordHasher.verify(password,account.passwordHash()))
                return Optional.empty();
            return Optional.of(new SessionUser(account.userId(),account.fullName(),account.email(),account.globalRole()));
        }finally{java.util.Arrays.fill(password, (char) 0);}
    }
    private static void requireText(String v,String label){
        if(v==null||v.isBlank())throw new IllegalArgumentException(label+" is required.");
    }
    private static void requireEmail(String email){
        requireText(email,"Email");
        if(!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw new IllegalArgumentException("Enter a valid email address.");
    }
}
