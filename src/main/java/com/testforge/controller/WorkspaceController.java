package com.testforge.controller;

import com.testforge.model.*;
import com.testforge.service.WorkspaceService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert.AlertType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public final class WorkspaceController {
    @FXML private Label welcomeLabel;
    @FXML private TabPane tabPane;

    private WorkspaceService service;
    private Runnable onLogout;
    private final List<ComboBox<Project>> projectSelectors=new ArrayList<>();
    @FXML private Label statusLabel;

    public void configure(SessionUser user,Runnable logout){
        service=new WorkspaceService(user);onLogout=logout;
        welcomeLabel.setText(user.fullName()+"  •  "+user.globalRole());
        statusLabel.getStyleClass().add("status-message");
        buildTabs();
    }

    @FXML private void logout(){if(onLogout!=null)onLogout.run();}

    private void buildTabs(){
        tabPane.getTabs().clear();
        tabPane.getTabs().add(tab("Dashboard",dashboardPage()));
        tabPane.getTabs().add(tab("Projects",projectsPage()));
        if(service.user().isAdmin())tabPane.getTabs().add(tab("Users & Access",usersPage()));
        tabPane.getTabs().add(tab("Requirements",requirementsPage()));
        tabPane.getTabs().add(tab("Test Cases",testCasesPage()));
        tabPane.getTabs().add(tab("Test Runs",runsPage()));
        tabPane.getTabs().add(tab("Defects",defectsPage()));
        tabPane.getTabs().add(tab("Reports",reportsPage()));
    }

    private Tab tab(String title,Node content){Tab t=new Tab(title,content);t.setClosable(false);return t;}

    private VBox page(String title){
        VBox root=new VBox(12);root.getStyleClass().add("page-root");
        Label heading=new Label(title);heading.getStyleClass().add("page-title");
        root.getChildren().add(heading);return root;
    }

    private VBox card(String title){
        VBox box=new VBox(10);box.getStyleClass().add("section-card");
        Label label=new Label(title);label.getStyleClass().add("card-title");box.getChildren().add(label);return box;
    }

    private TextField input(String hint){TextField f=new TextField();f.setPromptText(hint);f.setPrefWidth(170);return f;}
    private TextArea area(String hint){TextArea a=new TextArea();a.setPromptText(hint);a.setPrefRowCount(2);a.setWrapText(true);return a;}
    @FunctionalInterface private interface UiAction { void run() throws Exception; }
    private Button button(String text,UiAction action){Button b=new Button(text);b.setOnAction(e->safe(action));return b;}
    private HBox row(Node... nodes){HBox h=new HBox(8,nodes);h.getStyleClass().add("form-row");return h;}
    private void success(String text){statusLabel.setText(text);statusLabel.setStyle("-fx-text-fill: #47735c;");}
    private void safe(UiAction action){
        try{action.run();success("Operation completed.");}
        catch(Exception e){statusLabel.setText(message(e));statusLabel.setStyle("-fx-text-fill: #a13d3d;");
            Alert a=new Alert(AlertType.ERROR);a.setTitle("TESTFORGE");a.setHeaderText("Operation failed");a.setContentText(message(e));a.showAndWait();}
    }
    private String message(Throwable e){return e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();}
    private ComboBox<Project> projectCombo(){
        ComboBox<Project> combo=new ComboBox<>();
        try{combo.setItems(FXCollections.observableArrayList(service.projects()));}
        catch(Exception e){statusLabel.setText(message(e));}
        combo.setPromptText("Select project");combo.setPrefWidth(240);
        if(!combo.getItems().isEmpty())combo.getSelectionModel().selectFirst();
        projectSelectors.add(combo);
        return combo;
    }
    private long projectId(ComboBox<Project> combo){
        Project p=combo.getValue();if(p==null)throw new IllegalArgumentException("Select a project first.");return p.projectId();
    }
    private void refreshProjectSelectors(long preferredProjectId)throws Exception{
        List<Project> available=service.projects();
        for(ComboBox<Project> selector:projectSelectors){
            Long previous=selector.getValue()==null?null:selector.getValue().projectId();
            selector.setItems(FXCollections.observableArrayList(available));
            Project target=null;
            if(preferredProjectId>0)target=available.stream().filter(p->p.projectId()==preferredProjectId).findFirst().orElse(null);
            if(target==null&&previous!=null)target=available.stream().filter(p->p.projectId()==previous).findFirst().orElse(null);
            if(target==null&&!available.isEmpty())target=available.get(0);
            if(target!=null)selector.getSelectionModel().select(target);
            else selector.getSelectionModel().clearSelection();
        }
    }
    private <T> TableView<T> table(List<T> values,Column<T>... columns){
        TableView<T> view=new TableView<>(FXCollections.observableArrayList(values));
        for(Column<T> c:columns){
            TableColumn<T,String> tc=new TableColumn<>(c.title());
            tc.setCellValueFactory(data->new ReadOnlyStringWrapper(c.mapper().apply(data.getValue())));
            view.getColumns().add(tc);
        }
        view.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(view,Priority.ALWAYS);return view;
    }
    private record Column<T>(String title,Function<T,String> mapper){}
    private <T> Column<T> col(String title,Function<T,String> mapper){return new Column<>(title,mapper);}

    private Node dashboardPage(){
        VBox root=page("Quality Overview");ComboBox<Project> projects=projectCombo();
        Label metrics=new Label("Select a project to view current quality metrics.");
        metrics.setWrapText(true);metrics.getStyleClass().add("card-title");
        Button refresh=button("Refresh summary",()->{
            ProjectSummary s=service.report(projectId(projects));
            metrics.setText("Total run cases: "+s.total()+"     PASS: "+s.passed()+"     FAIL: "+s.failed()
                +"     BLOCKED: "+s.blocked()+"     NOT RUN: "+s.notRun()+"     Open defects: "+s.openDefects()
                +"     Pass rate: "+s.passRate()+"%");
        });
        root.getChildren().addAll(card("Project quality"),row(projects,refresh),metrics);
        if(!projects.getItems().isEmpty())refresh.fire();
        return root;
    }

    private Node projectsPage(){
        VBox root=page("Projects");VBox form=card("Create project");
        TextField key=input("Project key");TextField name=input("Project name");TextField description=input("Short description");
        TableView<Project> listing=table(loadProjects(),col("Key",Project::projectKey),col("Project",Project::name),
            col("Status",Project::status),col("Description",p->p.description()==null?"":p.description()));
        if(service.user().isAdmin()){
            form.getChildren().addAll(row(key,name),row(description,button("Create project",()->{
                Project created=service.createProject(key.getText(),name.getText(),description.getText());
                refreshProjectSelectors(created.projectId());
                key.clear();name.clear();description.clear();listing.setItems(FXCollections.observableArrayList(loadProjects()));
            })));
            root.getChildren().add(form);
        }else{
            form.getChildren().add(new Label("Projects assigned to your account."));
            root.getChildren().add(form);
        }
        root.getChildren().add(listing);return root;
    }
    private List<Project> loadProjects(){
        try{return service.projects();}catch(Exception e){statusLabel.setText(message(e));return List.of();}
    }

    private Node usersPage(){
        VBox root=page("Users & Project Access");
        VBox create=card("Create account");
        TextField fullName=input("Full name"),email=input("Email");
        PasswordField password=new PasswordField();password.setPromptText("Temporary password (10+ chars)");
        ComboBox<String> globalRole=new ComboBox<>(FXCollections.observableArrayList("USER","ADMIN"));
        globalRole.getSelectionModel().select("USER");
        TableView<UserAccount> usersTable=table(loadUsers(),col("ID",u->Long.toString(u.userId())),
            col("Name",UserAccount::fullName),col("Email",UserAccount::email),col("Role",UserAccount::globalRole));
        create.getChildren().addAll(row(fullName,email),row(password,globalRole,button("Create user",()->{
            service.createUser(fullName.getText(),email.getText(),password.getText().toCharArray(),globalRole.getValue());
            fullName.clear();email.clear();password.clear();usersTable.setItems(FXCollections.observableArrayList(loadUsers()));
        })));
        VBox access=card("Assign project membership");
        ComboBox<Project> project=projectCombo();
        ComboBox<UserAccount> account=new ComboBox<>(FXCollections.observableArrayList(loadUsers()));
        account.setPromptText("Select account");account.setPrefWidth(240);
        account.setCellFactory(v->new ListCell<>(){protected void updateItem(UserAccount u,boolean empty){
            super.updateItem(u,empty);setText(empty||u==null?null:u.fullName()+" — "+u.email());}});
        account.setButtonCell(new ListCell<>(){protected void updateItem(UserAccount u,boolean empty){
            super.updateItem(u,empty);setText(empty||u==null?"Select account":u.fullName()+" — "+u.email());}});
        ComboBox<String> role=new ComboBox<>(FXCollections.observableArrayList("PROJECT_MANAGER","TESTER","VIEWER"));
        role.getSelectionModel().select("TESTER");
        access.getChildren().addAll(row(project,account,role,button("Save membership",()->{
            if(account.getValue()==null)throw new IllegalArgumentException("Select a user.");
            service.addProjectMember(projectId(project),account.getValue().userId(),role.getValue());
        }),button("Reload options",()->{
            project.setItems(FXCollections.observableArrayList(service.projects()));
            if(!project.getItems().isEmpty())project.getSelectionModel().selectFirst();
            account.setItems(FXCollections.observableArrayList(loadUsers()));
        })));
        root.getChildren().addAll(create,usersTable,access);return root;
    }
    private List<UserAccount> loadUsers(){
        try{return service.users();}catch(Exception e){statusLabel.setText(message(e));return List.of();}
    }

    private Node requirementsPage(){
        VBox root=page("Requirements");ComboBox<Project> project=projectCombo();
        TextField key=input("Requirement ID");TextField title=input("Title");
        ComboBox<String> priority=new ComboBox<>(FXCollections.observableArrayList("CRITICAL","HIGH","MEDIUM","LOW"));
        priority.getSelectionModel().select("MEDIUM");
        TextArea description=area("Requirement description / acceptance criteria");
        TableView<Requirement> listing=table(List.of(),col("Key",Requirement::requirementKey),
            col("Title",Requirement::title),col("Priority",Requirement::priority),col("Status",Requirement::status));
        UiAction refresh=()->listing.setItems(FXCollections.observableArrayList(service.requirements(projectId(project))));
        project.setOnAction(e->{if(project.getValue()!=null)safe(refresh);});
        VBox form=card("Add requirement");
        form.getChildren().addAll(row(project,key,title,priority),description,
            button("Save requirement",()->{service.createRequirement(projectId(project),key.getText(),title.getText(),description.getText(),priority.getValue());
                key.clear();title.clear();description.clear();refresh.run();}));
        root.getChildren().addAll(form,listing);if(project.getValue()!=null)safe(refresh);else statusLabel.setText("Create a project first.");return root;
    }

    private Node testCasesPage(){
        VBox root=page("Test Cases");ComboBox<Project> project=projectCombo();
        TextField key=input("TC key"),title=input("Test case title");
        TextField preconditions=input("Preconditions");
        TextField expected=input("Expected result");
        TextField step=input("First test step / action");
        TextField testData=input("Test data");
        TextField requirementId=input("Requirement ID (optional)");
        ComboBox<String> priority=new ComboBox<>(FXCollections.observableArrayList("CRITICAL","HIGH","MEDIUM","LOW"));
        priority.getSelectionModel().select("MEDIUM");
        TableView<TestCase> listing=table(List.of(),col("Key",TestCase::caseKey),col("Title",TestCase::title),
            col("Priority",TestCase::priority),col("Status",TestCase::status));
        UiAction refresh=()->listing.setItems(FXCollections.observableArrayList(service.testCases(projectId(project))));
        project.setOnAction(e->{if(project.getValue()!=null)safe(refresh);});
        VBox form=card("Create test case");
        form.getChildren().addAll(row(project,key,title,priority),row(preconditions,expected),
            row(step,testData,requirementId),button("Save test case",()->{
                long req=requirementId.getText().isBlank()?0:Long.parseLong(requirementId.getText().trim());
                service.createTestCase(projectId(project),key.getText(),title.getText(),preconditions.getText(),
                    expected.getText(),priority.getValue(),step.getText(),testData.getText(),req);
                key.clear();title.clear();preconditions.clear();expected.clear();step.clear();testData.clear();requirementId.clear();refresh.run();
            }));
        root.getChildren().addAll(form,listing);if(project.getValue()!=null)safe(refresh);else statusLabel.setText("Create a project first.");return root;
    }

    private Node runsPage(){
        VBox root=page("Test Runs & Execution");ComboBox<Project> project=projectCombo();
        TextField code=input("Run code"),name=input("Run name"),environment=input("Environment"),build=input("Build version");
        TextField runId=input("Run ID"),caseIds=input("Test case IDs, comma-separated");
        TableView<TestRun> runs=table(List.of(),col("Code",TestRun::runCode),col("Name",TestRun::name),
            col("Environment",TestRun::environment),col("Status",TestRun::status));
        TableView<RunCase> cases=table(List.of(),col("Case",RunCase::caseKey),col("Title",RunCase::title),
            col("Result",RunCase::result),col("Actual result",c->c.actualResult()==null?"":c.actualResult()));
        UiAction refreshRuns=()->runs.setItems(FXCollections.observableArrayList(service.testRuns(projectId(project))));
        project.setOnAction(e->{if(project.getValue()!=null)safe(refreshRuns);});
        ComboBox<String> result=new ComboBox<>(FXCollections.observableArrayList("PASS","FAIL","BLOCKED"));
        result.getSelectionModel().select("PASS");
        TextField actual=input("Actual result (required for FAIL)");
        TextField notes=input("Execution note");
        VBox runForm=card("Create / populate a run");
        runForm.getChildren().addAll(row(project,code,name,environment,build),
            row(button("Create run",()->{long id=service.createRun(projectId(project),code.getText(),name.getText(),environment.getText(),build.getText());
                    runId.setText(Long.toString(id));code.clear();name.clear();refreshRuns.run();}),
                new Label("Selected run ID:"),runId),
            row(caseIds,button("Add test cases",()->{
                long id=Long.parseLong(runId.getText().trim());
                List<Long> ids=Arrays.stream(caseIds.getText().split(",")).map(String::trim).filter(s->!s.isEmpty())
                    .map(Long::parseLong).toList();
                service.addCasesToRun(id,ids);caseIds.clear();cases.setItems(FXCollections.observableArrayList(service.runCases(id)));
            })));
        VBox execute=card("Execute selected run case");
        Button refreshCases=button("Load run cases",()->cases.setItems(FXCollections.observableArrayList(
            service.runCases(Long.parseLong(runId.getText().trim())))));
        Button saveResult=button("Save result",()->{
            RunCase selected=cases.getSelectionModel().getSelectedItem();
            if(selected==null)throw new IllegalArgumentException("Select a run case in the table.");
            long id=Long.parseLong(runId.getText().trim());
            service.executeCase(id,selected.runCaseId(),result.getValue(),actual.getText(),notes.getText());
            cases.setItems(FXCollections.observableArrayList(service.runCases(id)));actual.clear();notes.clear();
        });
        execute.getChildren().addAll(row(result,actual,notes),row(refreshCases,saveResult));
        runs.getSelectionModel().selectedItemProperty().addListener((obs,oldValue,selected)->{
            if(selected!=null){runId.setText(Long.toString(selected.testRunId()));safe(()->cases.setItems(FXCollections.observableArrayList(service.runCases(selected.testRunId()))));}
        });
        root.getChildren().addAll(runForm,runs,execute,cases);if(project.getValue()!=null)safe(refreshRuns);else statusLabel.setText("Create a project first.");return root;
    }

    private Node defectsPage(){
        VBox root=page("Defect Tracking");ComboBox<Project> project=projectCombo();
        TextField sourceRunCase=input("Source run-case ID (optional)"),key=input("Defect key"),title=input("Title");
        TextArea description=area("Defect description"),steps=area("Steps to reproduce");
        TextField expected=input("Expected result"),actual=input("Actual result"),environment=input("Environment");
        ComboBox<String> severity=new ComboBox<>(FXCollections.observableArrayList("CRITICAL","HIGH","MEDIUM","LOW"));
        severity.getSelectionModel().select("MEDIUM");
        ComboBox<String> priority=new ComboBox<>(FXCollections.observableArrayList("URGENT","HIGH","MEDIUM","LOW"));
        priority.getSelectionModel().select("MEDIUM");
        TableView<Defect> listing=table(List.of(),col("Key",Defect::defectKey),col("Title",Defect::title),
            col("Severity",Defect::severity),col("Priority",Defect::priority),col("Status",Defect::status));
        UiAction refresh=()->listing.setItems(FXCollections.observableArrayList(service.defects(projectId(project))));
        project.setOnAction(e->{if(project.getValue()!=null)safe(refresh);});
        VBox create=card("Report defect");
        create.getChildren().addAll(row(project,sourceRunCase,key,title),row(severity,priority,environment),
            description,steps,row(expected,actual),button("Create defect",()->{
                long source=sourceRunCase.getText().isBlank()?0:Long.parseLong(sourceRunCase.getText().trim());
                service.createDefect(projectId(project),source,key.getText(),title.getText(),description.getText(),
                    steps.getText(),expected.getText(),actual.getText(),severity.getValue(),priority.getValue(),environment.getText());
                sourceRunCase.clear();key.clear();title.clear();description.clear();steps.clear();expected.clear();actual.clear();refresh.run();
            }));
        ComboBox<String> next=new ComboBox<>(FXCollections.observableArrayList(
            "CONFIRMED","IN_PROGRESS","FIXED","RETEST","CLOSED","REOPENED","REJECTED"));
        next.setPromptText("Next status");
        TextField comment=input("Comment");
        VBox update=card("Update selected defect");
        update.getChildren().addAll(row(next,button("Change status",()->{
            Defect d=listing.getSelectionModel().getSelectedItem();if(d==null)throw new IllegalArgumentException("Select a defect.");
            service.updateDefectStatus(d.defectId(),next.getValue());refresh.run();
        }),comment,button("Add comment",()->{
            Defect d=listing.getSelectionModel().getSelectedItem();if(d==null)throw new IllegalArgumentException("Select a defect.");
            service.addDefectComment(d.defectId(),comment.getText());comment.clear();
        })));
        root.getChildren().addAll(create,listing,update);if(project.getValue()!=null)safe(refresh);else statusLabel.setText("Create a project first.");return root;
    }

    private Node reportsPage(){
        VBox root=page("Reports & Traceability");ComboBox<Project> project=projectCombo();
        Label output=new Label("Select a project and generate the quality summary.");output.setWrapText(true);
        Button generate=button("Generate summary",()->{
            ProjectSummary s=service.report(projectId(project));
            String nl=System.lineSeparator();
            output.setText("Execution summary"+nl+"Total test executions: "+s.total()
                +nl+"Passed: "+s.passed()+nl+"Failed: "+s.failed()
                +nl+"Blocked: "+s.blocked()+nl+"Not run: "+s.notRun()
                +nl+"Open defects: "+s.openDefects()+nl+"Pass rate: "+s.passRate()+"%");
        });
        VBox card=card("Project report");card.getChildren().addAll(row(project,generate),output);
        root.getChildren().add(card);return root;
    }
}
