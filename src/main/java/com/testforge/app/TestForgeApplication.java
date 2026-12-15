package com.testforge.app;
import com.testforge.controller.LoginController;
import com.testforge.controller.WorkspaceController;
import com.testforge.model.SessionUser;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public final class TestForgeApplication extends Application {
    private Stage stage;
    @Override public void start(Stage stage)throws IOException{
        this.stage=stage;showLogin();
        stage.setTitle("TESTFORGE — Quality Workspace");
        stage.setMinWidth(460);
        stage.setMinHeight(620);
        stage.show();
    }
    private void showLogin()throws IOException{
        FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Scene scene=new Scene(loader.load(),460,620);
        addStylesheet(scene);
        LoginController controller=loader.getController();
        controller.setOnAuthenticated(this::showWorkspace);
        stage.setMinWidth(460);
        stage.setMinHeight(620);
        stage.setScene(scene);stage.centerOnScreen();
    }
    private void showWorkspace(SessionUser user){
        try{
            FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/workspace.fxml"));
            Scene scene=new Scene(loader.load(),1366,820);addStylesheet(scene);
            WorkspaceController controller=loader.getController();
            controller.configure(user,()->{
                try{showLogin();}catch(IOException e){throw new IllegalStateException("Cannot return to login.",e);}
            });
            stage.setMinWidth(1100);
            stage.setMinHeight(720);
            stage.setScene(scene);stage.centerOnScreen();
        }catch(IOException e){
            throw new IllegalStateException("Cannot load the workspace screen.",e);
        }
    }
    private void addStylesheet(Scene scene){
        var css=getClass().getResource("/css/theme.css");
        if(css!=null)scene.getStylesheets().add(css.toExternalForm());
    }
    public static void main(String[] args){launch(args);}
}
