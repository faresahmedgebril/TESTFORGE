package com.testforge.desktop;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TestForgeDesktopApp extends Application {

    private final Label pageTitle = new Label("Overview");
    private final VBox pageContent = new VBox(12);

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        root.setLeft(createSidebar());
        root.setTop(createTopBar());

        pageContent.getStyleClass().add("page-content");
        pageContent.setPadding(new Insets(28));
        showPage("Overview");
        root.setCenter(pageContent);

        Scene scene = new Scene(root, 1366, 768);
        var stylesheet = getClass().getResource("/styles/theme.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        stage.setTitle("TestForge | Quality Workspace");
        stage.setMinWidth(1024);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(24, 16, 20, 16));
        sidebar.setPrefWidth(236);

        Label brand = new Label("TESTFORGE");
        brand.getStyleClass().add("brand");

        Label subtitle = new Label("QUALITY WORKSPACE");
        subtitle.getStyleClass().add("sidebar-subtitle");

        VBox navigation = new VBox(6);
        navigation.getStyleClass().add("navigation");
        for (String item : new String[]{
                "Overview", "Projects", "Requirements", "Test Suites",
                "Test Runs", "Defects", "Reports"
        }) {
            Button button = new Button(item);
            button.getStyleClass().add("navigation-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> showPage(item));
            navigation.getChildren().add(button);
        }

        Label bottomLabel = new Label("MVP • V-MODEL");
        bottomLabel.getStyleClass().add("sidebar-footer");
        VBox.setVgrow(navigation, Priority.ALWAYS);
        sidebar.getChildren().addAll(brand, subtitle, navigation, bottomLabel);
        return sidebar;
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(12);
        topBar.getStyleClass().add("top-bar");
        topBar.setPadding(new Insets(18, 28, 18, 28));
        topBar.setAlignment(Pos.CENTER_LEFT);

        pageTitle.getStyleClass().add("page-title");
        Label projectContext = new Label("No project selected");
        projectContext.getStyleClass().add("project-context");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userBadge = new Label("TF");
        userBadge.getStyleClass().add("user-badge");
        topBar.getChildren().addAll(pageTitle, spacer, projectContext, userBadge);
        return topBar;
    }

    private void showPage(String page) {
        pageTitle.setText(page);
        pageContent.getChildren().clear();

        Label heading = new Label(page);
        heading.getStyleClass().add("content-heading");

        Label message = new Label(
                "The " + page.toLowerCase()
                        + " workspace will appear here after its requirements, API, and tests are implemented."
        );
        message.getStyleClass().add("content-message");
        message.setWrapText(true);

        Label state = new Label("No project selected");
        state.getStyleClass().add("empty-state-title");

        Label hint = new Label(
                "Select or create a project to begin. TestForge will keep requirements, test cases, executions, and defects linked."
        );
        hint.getStyleClass().add("empty-state-description");
        hint.setWrapText(true);

        VBox emptyPanel = new VBox(12, state, hint);
        emptyPanel.getStyleClass().add("empty-state-panel");
        emptyPanel.setPadding(new Insets(28));
        emptyPanel.setMaxWidth(620);

        pageContent.getChildren().addAll(heading, message, emptyPanel);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
