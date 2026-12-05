package com.testforge.controller;
import com.testforge.model.SessionUser;
import com.testforge.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import java.sql.SQLException;
import java.util.function.Consumer;

public final class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private VBox bootstrapFields;
    @FXML private TextField adminNameField;
    @FXML private TextField adminEmailField;
    @FXML private PasswordField adminPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button loginButton;
    @FXML private Button createAdminButton;
    @FXML private Label messageLabel;
    private final AuthService auth=new AuthService();
    private Consumer<SessionUser> authenticated;

    @FXML private void initialize(){
        try{
            boolean bootstrap=auth.needsBootstrap();
            bootstrapFields.setVisible(bootstrap);bootstrapFields.setManaged(bootstrap);
            loginButton.setDisable(bootstrap);
            if(bootstrap)messageLabel.setText("Set up the first administrator to start TESTFORGE.");
        }catch(SQLException e){showError("Database connection failed: "+e.getMessage());}
    }
    public void setOnAuthenticated(Consumer<SessionUser> callback){authenticated=callback;}
    @FXML private void login(){
        try{
            var result=auth.login(emailField.getText(),passwordField.getText().toCharArray());
            if(result.isEmpty()){showError("Email or password is incorrect, or the account is disabled.");return;}
            messageLabel.setText("Signed in successfully.");
            if(authenticated!=null)authenticated.accept(result.get());
        }catch(Exception e){showError(message(e));}
        finally{passwordField.clear();}
    }
    @FXML private void createAdmin(){
        char[] password=adminPasswordField.getText().toCharArray();
        try{
            if(!adminPasswordField.getText().equals(confirmPasswordField.getText())){
                showError("The passwords do not match.");return;
            }
            auth.createFirstAdmin(adminNameField.getText(),adminEmailField.getText(),password);
            bootstrapFields.setVisible(false);bootstrapFields.setManaged(false);
            loginButton.setDisable(false);emailField.setText(adminEmailField.getText());
            messageLabel.setText("Administrator created. Sign in with your new account.");
        }catch(Exception e){showError(message(e));}
        finally{
            java.util.Arrays.fill(password,'\0');
            adminPasswordField.clear();confirmPasswordField.clear();
        }
    }
    private void showError(String text){messageLabel.setText(text);messageLabel.getStyleClass().setAll("message","message-error");}
    private String message(Throwable e){return e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();}
}
