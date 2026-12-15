package com.testforge.controller;

import com.testforge.model.*;
import com.testforge.service.WorkspaceService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public final class WorkspaceController {
    @FXML private VBox navigationBox;
    @FXML private StackPane pageHost;
    @FXML private Label welcomeLabel;
    @FXML private Label currentPageTitle;
    @FXML private Label statusLabel;
    @FXML private TextField searchField;

    private WorkspaceService service;
    private Runnable onLogout;

    private final Map<String, Supplier<Node>> pageFactories = new LinkedHashMap<>();
    private final Map<String, Node> pageCache = new HashMap<>();
    private final Map<String, Button> navigationButtons = new HashMap<>();
    private final List<ComboBox<Project>> projectSelectors = new ArrayList<>();

    public void configure(SessionUser user, Runnable logout) {
        service = new WorkspaceService(user);
        onLogout = logout;
        welcomeLabel.setText(user.fullName() + "  •  " + user.globalRole());
        statusLabel.setText("Ready");
        statusLabel.getStyleClass().add("status-message");
        registerPages();
        buildNavigation();
        showPage("Home");
    }

    @FXML
    private void logout() {
        if (onLogout != null) onLogout.run();
    }

    @FXML
    private void searchWorkspace() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        if (query.isBlank()) {
            showInfo("Search", "Type a project, requirement, test case, run or defect to search.");
            return;
        }

        List<String> matches = new ArrayList<>();
        safe(() -> {
            for (Project project : service.projects()) {
                String projectLabel = project.projectKey() + " — " + project.name();
                if (contains(projectLabel, query)) matches.add("Project: " + projectLabel);

                for (Requirement item : service.requirements(project.projectId())) {
                    if (contains(item.requirementKey() + " " + item.title(), query)) {
                        matches.add("Requirement: " + item.requirementKey() + " — " + item.title());
                    }
                }
                for (TestSuite suite : service.testSuites(project.projectId())) {
                    if (contains(suite.name(), query)) matches.add("Test Suite: " + suite.name());
                }
                for (TestCase item : service.testCases(project.projectId())) {
                    if (contains(item.caseKey() + " " + item.title(), query)) {
                        matches.add("Test Case: " + item.caseKey() + " — " + item.title());
                    }
                }
                for (TestRun item : service.testRuns(project.projectId())) {
                    if (contains(item.runCode() + " " + item.name(), query)) {
                        matches.add("Test Run: " + item.runCode() + " — " + item.name());
                    }
                }
                for (Defect item : service.defects(project.projectId())) {
                    if (contains(item.defectKey() + " " + item.title(), query)) {
                        matches.add("Defect: " + item.defectKey() + " — " + item.title());
                    }
                }
            }
            showInfo("Search results", matches.isEmpty()
                ? "No matching records were found."
                : String.join(System.lineSeparator(), matches.subList(0, Math.min(matches.size(), 40))));
        });
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private void registerPages() {
        pageFactories.clear();
        pageFactories.put("Home", this::dashboardPage);
        pageFactories.put("Projects", this::projectsPage);
        pageFactories.put("Requirements", this::requirementsPage);
        pageFactories.put("Test Suites", this::testSuitesPage);
        pageFactories.put("Test Cases", this::testCasesPage);
        pageFactories.put("Test Runs", this::runsPage);
        pageFactories.put("Defects", this::defectsPage);
        pageFactories.put("Reports", this::reportsPage);
        pageFactories.put("Team", this::teamPage);
        pageFactories.put("Settings", this::settingsPage);
    }

    private void buildNavigation() {
        navigationBox.getChildren().clear();
        addNavigationItem("Home", "⌂");
        addNavigationItem("Projects", "▣");
        addNavigationItem("Requirements", "▤");
        addNavigationItem("Test Suites", "▱");
        addNavigationItem("Test Cases", "✓");
        addNavigationItem("Test Runs", "▷");
        addNavigationItem("Defects", "⚠");
        addNavigationItem("Reports", "▥");
        addNavigationItem("Team", "♙");
        addNavigationItem("Settings", "⚙");
    }

    private void addNavigationItem(String pageName, String symbol) {
        Button button = new Button(symbol + "    " + pageName);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("nav-button");
        button.setOnAction(event -> showPage(pageName));
        navigationButtons.put(pageName, button);
        navigationBox.getChildren().add(button);
    }

    private void showPage(String pageName) {
        Supplier<Node> factory = pageFactories.get(pageName);
        if (factory == null) return;

        Node view = pageCache.get(pageName);
        if (view == null) {
            Node page = factory.get();
            ScrollPane scroll = new ScrollPane(page);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.getStyleClass().add("page-scroll");
            view = scroll;
            pageCache.put(pageName, view);
        }

        pageHost.getChildren().setAll(view);
        currentPageTitle.setText(pageName);
        navigationButtons.forEach((name, button) -> {
            button.getStyleClass().remove("nav-button-active");
            if (name.equals(pageName)) button.getStyleClass().add("nav-button-active");
        });
        statusLabel.setText("Viewing " + pageName);
    }

    private VBox page(String title, String subtitle) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-root");

        VBox heading = new VBox(5);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("page-subtitle");
        subtitleLabel.setWrapText(true);
        heading.getChildren().addAll(titleLabel, subtitleLabel);

        root.getChildren().add(heading);
        return root;
    }

    private VBox card(String title) {
        VBox box = new VBox(12);
        box.getStyleClass().add("section-card");
        Label label = new Label(title);
        label.getStyleClass().add("card-title");
        box.getChildren().add(label);
        return box;
    }

    private VBox metricCard(String title, String initialValue, String styleClass) {
        VBox box = new VBox(7);
        box.getStyleClass().addAll("metric-card", styleClass);
        Label value = new Label(initialValue);
        value.getStyleClass().add("metric-value");
        Label caption = new Label(title);
        caption.getStyleClass().add("metric-caption");
        box.getChildren().addAll(value, caption);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private TextField input(String hint) {
        TextField field = new TextField();
        field.setPromptText(hint);
        field.setPrefWidth(190);
        return field;
    }

    private TextArea area(String hint) {
        TextArea textArea = new TextArea();
        textArea.setPromptText(hint);
        textArea.setPrefRowCount(2);
        textArea.setWrapText(true);
        return textArea;
    }

    @FunctionalInterface
    private interface UiAction {
        void run() throws Exception;
    }

    private Button button(String text, UiAction action) {
        Button button = new Button(text);
        button.setOnAction(event -> safe(action));
        return button;
    }

    private HBox row(Node... nodes) {
        HBox row = new HBox(10, nodes);
        row.getStyleClass().add("form-row");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void safe(UiAction action) {
        try {
            action.run();
            statusLabel.setText("Operation completed.");
            statusLabel.setStyle("-fx-text-fill: #14845b;");
        } catch (Exception error) {
            String text = message(error);
            statusLabel.setText(text);
            statusLabel.setStyle("-fx-text-fill: #bd3d45;");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            Window owner = pageHost.getScene() == null ? null : pageHost.getScene().getWindow();
            if (owner != null) alert.initOwner(owner);
            alert.setTitle("TESTFORGE");
            alert.setHeaderText("Operation failed");
            alert.setContentText(text);
            alert.showAndWait();
        }
    }

    private String message(Throwable error) {
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        Window window = pageHost.getScene() == null ? null : pageHost.getScene().getWindow();
        if (window != null) alert.initOwner(window);
        alert.setTitle("TESTFORGE");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private ComboBox<Project> projectCombo() {
        ComboBox<Project> combo = new ComboBox<>();
        try {
            combo.setItems(FXCollections.observableArrayList(service.projects()));
        } catch (Exception error) {
            statusLabel.setText(message(error));
        }
        combo.setPromptText("Select project");
        combo.setPrefWidth(245);
        if (!combo.getItems().isEmpty()) combo.getSelectionModel().selectFirst();
        projectSelectors.add(combo);
        return combo;
    }

    private long projectId(ComboBox<Project> combo) {
        Project project = combo.getValue();
        if (project == null) throw new IllegalArgumentException("Select a project first.");
        return project.projectId();
    }

    private void refreshProjectSelectors(long preferredProjectId) throws Exception {
        List<Project> available = service.projects();
        for (ComboBox<Project> selector : projectSelectors) {
            Long previous = selector.getValue() == null ? null : selector.getValue().projectId();
            selector.setItems(FXCollections.observableArrayList(available));
            Project target = null;
            if (preferredProjectId > 0) {
                target = available.stream()
                    .filter(project -> project.projectId() == preferredProjectId)
                    .findFirst().orElse(null);
            }
            if (target == null && previous != null) {
                target = available.stream()
                    .filter(project -> project.projectId() == previous)
                    .findFirst().orElse(null);
            }
            if (target == null && !available.isEmpty()) target = available.get(0);
            if (target != null) selector.getSelectionModel().select(target);
            else selector.getSelectionModel().clearSelection();
        }
    }

    private <T> TableView<T> table(List<T> values, Column<T>... columns) {
        TableView<T> view = new TableView<>(FXCollections.observableArrayList(values));
        view.getStyleClass().add("data-table");
        for (Column<T> column : columns) {
            TableColumn<T, String> tableColumn = new TableColumn<>(column.title());
            tableColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(column.mapper().apply(data.getValue())));
            view.getColumns().add(tableColumn);
        }
        view.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        view.setPrefHeight(330);
        VBox.setVgrow(view, Priority.ALWAYS);
        return view;
    }

    private record Column<T>(String title, Function<T, String> mapper) { }

    private <T> Column<T> col(String title, Function<T, String> mapper) {
        return new Column<>(title, mapper);
    }

    private List<Project> loadProjects() {
        try {
            return service.projects();
        } catch (Exception error) {
            statusLabel.setText(message(error));
            return List.of();
        }
    }

    private List<UserAccount> loadUsers() {
        try {
            return service.users();
        } catch (Exception error) {
            statusLabel.setText(message(error));
            return List.of();
        }
    }

    private Node dashboardPage() {
        VBox root = page("Quality Overview",
            "Monitor execution progress, defect levels and the quality status of your projects.");

        ComboBox<Project> project = projectCombo();
        Label passRateText = new Label("Choose a project to load its execution summary.");
        passRateText.getStyleClass().add("summary-note");

        VBox total = metricCard("Total Executions", "—", "metric-blue");
        VBox passed = metricCard("Passed", "—", "metric-green");
        VBox failed = metricCard("Failed", "—", "metric-red");
        VBox blocked = metricCard("Blocked", "—", "metric-orange");
        VBox open = metricCard("Open Defects", "—", "metric-purple");

        Button refresh = button("Refresh Overview", () -> {
            ProjectSummary summary = service.report(projectId(project));
            ((Label) total.getChildren().get(0)).setText(Long.toString(summary.total()));
            ((Label) passed.getChildren().get(0)).setText(Long.toString(summary.passed()));
            ((Label) failed.getChildren().get(0)).setText(Long.toString(summary.failed()));
            ((Label) blocked.getChildren().get(0)).setText(Long.toString(summary.blocked()));
            ((Label) open.getChildren().get(0)).setText(Long.toString(summary.openDefects()));
            passRateText.setText("Pass rate: " + summary.passRate() + "%  •  Not run: " + summary.notRun());
        });

        HBox metrics = new HBox(12, total, passed, failed, blocked, open);
        metrics.getStyleClass().add("metric-row");

        VBox summary = card("Project Quality");
        summary.getChildren().addAll(row(project, refresh), metrics, passRateText);

        TableView<Project> projectsTable = table(loadProjects(),
            col("Key", Project::projectKey),
            col("Project", Project::name),
            col("Status", Project::status),
            col("Description", item -> item.description() == null ? "—" : item.description()));

        VBox projectsCard = card("Your Projects");
        projectsCard.getChildren().add(projectsTable);
        root.getChildren().addAll(summary, projectsCard);

        if (project.getValue() != null) refresh.fire();
        return root;
    }

    private Node projectsPage() {
        VBox root = page("Projects", "Create and review the projects available in your workspace.");

        VBox form = card("Create Project");
        TextField key = input("Project key");
        TextField name = input("Project name");
        TextField description = input("Short description");
        TableView<Project> listing = table(loadProjects(),
            col("Key", Project::projectKey),
            col("Project", Project::name),
            col("Status", Project::status),
            col("Description", item -> item.description() == null ? "—" : item.description()));

        if (service.user().isAdmin()) {
            form.getChildren().addAll(
                row(key, name),
                row(description, button("Create Project", () -> {
                    Project created = service.createProject(key.getText(), name.getText(), description.getText());
                    refreshProjectSelectors(created.projectId());
                    key.clear();
                    name.clear();
                    description.clear();
                    listing.setItems(FXCollections.observableArrayList(loadProjects()));
                }))
            );
        } else {
            form.getChildren().add(new Label("Projects assigned to your account are listed below."));
        }

        root.getChildren().addAll(form, cardWithContent("Project Directory", listing));
        return root;
    }

    private VBox cardWithContent(String title, Node content) {
        VBox box = card(title);
        box.getChildren().add(content);
        return box;
    }

    private Node requirementsPage() {
        VBox root = page("Requirements", "Capture project requirements and acceptance criteria.");

        ComboBox<Project> project = projectCombo();
        TextField key = input("Requirement ID");
        TextField title = input("Requirement title");
        ComboBox<String> priority = new ComboBox<>(
            FXCollections.observableArrayList("CRITICAL", "HIGH", "MEDIUM", "LOW"));
        priority.getSelectionModel().select("MEDIUM");
        TextArea description = area("Requirement description / acceptance criteria");

        TableView<Requirement> listing = table(List.of(),
            col("Key", Requirement::requirementKey),
            col("Title", Requirement::title),
            col("Priority", Requirement::priority),
            col("Status", Requirement::status));

        UiAction refresh = () -> listing.setItems(
            FXCollections.observableArrayList(service.requirements(projectId(project))));
        project.setOnAction(event -> {
            if (project.getValue() != null) safe(refresh);
        });

        VBox form = card("Add Requirement");
        form.getChildren().addAll(
            row(project, key, title, priority),
            description,
            button("Save Requirement", () -> {
                service.createRequirement(projectId(project), key.getText(), title.getText(),
                    description.getText(), priority.getValue());
                key.clear();
                title.clear();
                description.clear();
                refresh.run();
            })
        );

        root.getChildren().addAll(form, cardWithContent("Requirement List", listing));
        if (project.getValue() != null) safe(refresh);
        return root;
    }

    private Node testSuitesPage() {
        VBox root = page("Test Suites", "Organize test cases into logical groups for easier planning and execution.");

        ComboBox<Project> project = projectCombo();
        TextField name = input("Suite name");
        TextArea description = area("What does this suite cover?");
        TableView<TestSuite> listing = table(List.of(),
            col("Suite ID", suite -> Long.toString(suite.suiteId())),
            col("Suite", TestSuite::name),
            col("Description", suite -> suite.description() == null ? "—" : suite.description()),
            col("Test Cases", suite -> Long.toString(suite.testCaseCount())));

        UiAction refresh = () -> listing.setItems(
            FXCollections.observableArrayList(service.testSuites(projectId(project))));
        project.setOnAction(event -> {
            if (project.getValue() != null) safe(refresh);
        });

        VBox form = card("Create Test Suite");
        form.getChildren().addAll(
            row(project, name),
            description,
            button("Create Suite", () -> {
                service.createTestSuite(projectId(project), name.getText(), description.getText());
                name.clear();
                description.clear();
                refresh.run();
            })
        );

        root.getChildren().addAll(form, cardWithContent("Suites in Selected Project", listing));
        if (project.getValue() != null) safe(refresh);
        return root;
    }

    private Node testCasesPage() {
        VBox root = page("Test Cases", "Create, categorize and review test cases for the selected project.");

        ComboBox<Project> project = projectCombo();
        ComboBox<TestSuite> suite = new ComboBox<>();
        suite.setPromptText("Select suite (optional)");
        suite.setPrefWidth(220);

        TextField key = input("TC key");
        TextField title = input("Test case title");
        TextField preconditions = input("Preconditions");
        TextField expected = input("Expected result");
        TextField step = input("First test step / action");
        TextField testData = input("Test data");
        TextField requirementId = input("Requirement ID (optional)");

        ComboBox<String> priority = new ComboBox<>(
            FXCollections.observableArrayList("CRITICAL", "HIGH", "MEDIUM", "LOW"));
        priority.getSelectionModel().select("MEDIUM");

        TableView<TestCase> listing = table(List.of(),
            col("ID", testCase -> Long.toString(testCase.testCaseId())),
            col("Key", TestCase::caseKey),
            col("Title", TestCase::title),
            col("Priority", TestCase::priority),
            col("Status", TestCase::status));

        UiAction refreshCases = () -> listing.setItems(
            FXCollections.observableArrayList(service.testCases(projectId(project))));
        UiAction refreshSuites = () -> {
            List<TestSuite> available = service.testSuites(projectId(project));
            suite.setItems(FXCollections.observableArrayList(available));
            if (!available.isEmpty()) suite.getSelectionModel().selectFirst();
            else suite.getSelectionModel().clearSelection();
        };

        project.setOnAction(event -> {
            if (project.getValue() != null) {
                safe(() -> {
                    refreshSuites.run();
                    refreshCases.run();
                });
            }
        });

        VBox form = card("Create Test Case");
        form.getChildren().addAll(
            row(project, suite, priority),
            row(key, title),
            row(preconditions, expected),
            row(step, testData, requirementId),
            button("Save Test Case", () -> {
                long req = requirementId.getText().isBlank()
                    ? 0 : Long.parseLong(requirementId.getText().trim());
                long suiteId = suite.getValue() == null ? 0 : suite.getValue().suiteId();

                service.createTestCase(projectId(project), suiteId, key.getText(), title.getText(),
                    preconditions.getText(), expected.getText(), priority.getValue(),
                    step.getText(), testData.getText(), req);

                key.clear();
                title.clear();
                preconditions.clear();
                expected.clear();
                step.clear();
                testData.clear();
                requirementId.clear();
                refreshCases.run();
                refreshSuites.run();
            })
        );

        root.getChildren().addAll(form, cardWithContent("Test Case Repository", listing));
        if (project.getValue() != null) {
            safe(() -> {
                refreshSuites.run();
                refreshCases.run();
            });
        }
        return root;
    }

    private Node runsPage() {
        VBox root = page("Test Runs", "Plan runs, add test cases and record execution results.");

        ComboBox<Project> project = projectCombo();
        TextField code = input("Run code");
        TextField name = input("Run name");
        TextField environment = input("Environment");
        TextField build = input("Build version");
        TextField runId = input("Selected run ID");
        runId.setEditable(false);
        TextField caseIds = input("Test case IDs, comma-separated");

        TableView<TestRun> runs = table(List.of(),
            col("Code", TestRun::runCode),
            col("Name", TestRun::name),
            col("Environment", TestRun::environment),
            col("Build", item -> item.buildVersion() == null ? "—" : item.buildVersion()),
            col("Status", TestRun::status));

        TableView<RunCase> cases = table(List.of(),
            col("Case", RunCase::caseKey),
            col("Title", RunCase::title),
            col("Result", RunCase::result),
            col("Actual Result", item -> item.actualResult() == null ? "—" : item.actualResult()));

        UiAction refreshRuns = () -> runs.setItems(
            FXCollections.observableArrayList(service.testRuns(projectId(project))));
        project.setOnAction(event -> {
            if (project.getValue() != null) safe(refreshRuns);
        });

        ComboBox<String> result = new ComboBox<>(
            FXCollections.observableArrayList("PASS", "FAIL", "BLOCKED"));
        result.getSelectionModel().select("PASS");
        TextField actual = input("Actual result (required for FAIL)");
        TextField notes = input("Execution note");

        VBox runForm = card("Create / Populate a Run");
        runForm.getChildren().addAll(
            row(project, code, name),
            row(environment, build),
            row(
                button("Create Run", () -> {
                    long id = service.createRun(projectId(project), code.getText(), name.getText(),
                        environment.getText(), build.getText());
                    runId.setText(Long.toString(id));
                    code.clear();
                    name.clear();
                    refreshRuns.run();
                }),
                new Label("Selected run ID:"),
                runId
            ),
            row(caseIds, button("Add Test Cases", () -> {
                long id = Long.parseLong(runId.getText().trim());
                List<Long> ids = Arrays.stream(caseIds.getText().split(","))
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .map(Long::parseLong)
                    .toList();
                service.addCasesToRun(id, ids);
                caseIds.clear();
                cases.setItems(FXCollections.observableArrayList(service.runCases(id)));
            }))
        );

        VBox execute = card("Execute Selected Run Case");
        Button loadCases = button("Load Run Cases", () ->
            cases.setItems(FXCollections.observableArrayList(
                service.runCases(Long.parseLong(runId.getText().trim())))));
        Button saveResult = button("Save Result", () -> {
            RunCase selected = cases.getSelectionModel().getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Select a run case in the table.");
            long id = Long.parseLong(runId.getText().trim());
            service.executeCase(id, selected.runCaseId(), result.getValue(), actual.getText(), notes.getText());
            cases.setItems(FXCollections.observableArrayList(service.runCases(id)));
            actual.clear();
            notes.clear();
        });
        execute.getChildren().addAll(row(result, actual, notes), row(loadCases, saveResult));

        runs.getSelectionModel().selectedItemProperty().addListener((observable, oldRun, selected) -> {
            if (selected != null) {
                runId.setText(Long.toString(selected.testRunId()));
                safe(() -> cases.setItems(
                    FXCollections.observableArrayList(service.runCases(selected.testRunId()))));
            }
        });

        root.getChildren().addAll(runForm, cardWithContent("Test Runs", runs),
            execute, cardWithContent("Run Cases", cases));
        if (project.getValue() != null) safe(refreshRuns);
        return root;
    }

    private Node defectsPage() {
        VBox root = page("Defect Tracking", "Report defects, follow their lifecycle and keep reproduction details together.");

        ComboBox<Project> project = projectCombo();
        TextField sourceRunCase = input("Source run-case ID (optional)");
        TextField key = input("Defect key");
        TextField title = input("Defect title");
        TextArea description = area("Defect description");
        TextArea steps = area("Steps to reproduce");
        TextField expected = input("Expected result");
        TextField actual = input("Actual result");
        TextField environment = input("Environment");

        ComboBox<String> severity = new ComboBox<>(
            FXCollections.observableArrayList("CRITICAL", "HIGH", "MEDIUM", "LOW"));
        severity.getSelectionModel().select("MEDIUM");
        ComboBox<String> priority = new ComboBox<>(
            FXCollections.observableArrayList("URGENT", "HIGH", "MEDIUM", "LOW"));
        priority.getSelectionModel().select("MEDIUM");

        TableView<Defect> listing = table(List.of(),
            col("Key", Defect::defectKey),
            col("Title", Defect::title),
            col("Severity", Defect::severity),
            col("Priority", Defect::priority),
            col("Status", Defect::status));

        UiAction refresh = () -> listing.setItems(
            FXCollections.observableArrayList(service.defects(projectId(project))));
        project.setOnAction(event -> {
            if (project.getValue() != null) safe(refresh);
        });

        VBox create = card("Report Defect");
        create.getChildren().addAll(
            row(project, sourceRunCase, key),
            row(title, severity, priority, environment),
            description,
            steps,
            row(expected, actual),
            button("Create Defect", () -> {
                long source = sourceRunCase.getText().isBlank()
                    ? 0 : Long.parseLong(sourceRunCase.getText().trim());
                service.createDefect(projectId(project), source, key.getText(), title.getText(),
                    description.getText(), steps.getText(), expected.getText(), actual.getText(),
                    severity.getValue(), priority.getValue(), environment.getText());

                sourceRunCase.clear();
                key.clear();
                title.clear();
                description.clear();
                steps.clear();
                expected.clear();
                actual.clear();
                refresh.run();
            })
        );

        ComboBox<String> next = new ComboBox<>(FXCollections.observableArrayList(
            "CONFIRMED", "IN_PROGRESS", "FIXED", "RETEST", "CLOSED", "REOPENED", "REJECTED"));
        next.setPromptText("Next status");
        TextField comment = input("Comment");

        VBox update = card("Update Selected Defect");
        update.getChildren().addAll(
            row(next, button("Change Status", () -> {
                Defect defect = listing.getSelectionModel().getSelectedItem();
                if (defect == null) throw new IllegalArgumentException("Select a defect.");
                service.updateDefectStatus(defect.defectId(), next.getValue());
                refresh.run();
            })),
            row(comment, button("Add Comment", () -> {
                Defect defect = listing.getSelectionModel().getSelectedItem();
                if (defect == null) throw new IllegalArgumentException("Select a defect.");
                service.addDefectComment(defect.defectId(), comment.getText());
                comment.clear();
            }))
        );

        root.getChildren().addAll(create, cardWithContent("Defect Register", listing), update);
        if (project.getValue() != null) safe(refresh);
        return root;
    }

    private Node reportsPage() {
        VBox root = page("Reports & Traceability", "Generate a project-level execution summary and review key quality indicators.");

        ComboBox<Project> project = projectCombo();
        Label total = new Label("—");
        Label passed = new Label("—");
        Label failed = new Label("—");
        Label blocked = new Label("—");
        Label notRun = new Label("—");
        Label open = new Label("—");
        Label rate = new Label("Select a project and generate the report.");
        rate.getStyleClass().add("summary-note");

        HBox metrics = new HBox(12,
            reportMetric("Total Executions", total),
            reportMetric("Passed", passed),
            reportMetric("Failed", failed),
            reportMetric("Blocked", blocked),
            reportMetric("Not Run", notRun),
            reportMetric("Open Defects", open));

        Button generate = button("Generate Summary", () -> {
            ProjectSummary summary = service.report(projectId(project));
            total.setText(Long.toString(summary.total()));
            passed.setText(Long.toString(summary.passed()));
            failed.setText(Long.toString(summary.failed()));
            blocked.setText(Long.toString(summary.blocked()));
            notRun.setText(Long.toString(summary.notRun()));
            open.setText(Long.toString(summary.openDefects()));
            rate.setText("Pass rate: " + summary.passRate() + "%");
        });

        VBox output = card("Execution Summary");
        output.getChildren().addAll(row(project, generate), metrics, rate);
        root.getChildren().add(output);
        if (project.getValue() != null) generate.fire();
        return root;
    }

    private VBox reportMetric(String title, Label value) {
        VBox box = new VBox(6, value, new Label(title));
        box.getStyleClass().add("report-metric");
        value.getStyleClass().add("report-metric-value");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private Node teamPage() {
        VBox root = page("Team", "Manage project membership and workspace accounts.");

        ComboBox<Project> project = projectCombo();
        TableView<ProjectMember> members = table(List.of(),
            col("User ID", member -> Long.toString(member.userId())),
            col("Name", ProjectMember::fullName),
            col("Email", ProjectMember::email),
            col("Project Role", ProjectMember::projectRole),
            col("Joined", ProjectMember::joinedAt));

        UiAction refreshMembers = () -> members.setItems(
            FXCollections.observableArrayList(service.projectMembers(projectId(project))));

        VBox membership = card("Project Membership");
        ComboBox<String> role = new ComboBox<>(
            FXCollections.observableArrayList("PROJECT_MANAGER", "TESTER", "VIEWER"));
        role.getSelectionModel().select("TESTER");

        TextField memberId = input("Member user ID");
        ComboBox<UserAccount> account = new ComboBox<>();
        account.setPromptText("Choose account");
        account.setPrefWidth(250);
        account.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(UserAccount item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.fullName() + " — " + item.email());
            }
        });
        account.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(UserAccount item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Choose account" : item.fullName() + " — " + item.email());
            }
        });

        Button addMember = button("Add / Update Member", () -> {
            long id;
            if (service.user().isAdmin()) {
                if (account.getValue() == null) throw new IllegalArgumentException("Choose an account.");
                id = account.getValue().userId();
            } else {
                id = Long.parseLong(memberId.getText().trim());
            }
            service.addProjectMember(projectId(project), id, role.getValue());
            memberId.clear();
            refreshMembers.run();
        });

        Label managerHint = new Label("Only project managers and administrators can change membership.");
        managerHint.getStyleClass().add("helper-text");
        membership.getChildren().addAll(row(project), row(account, memberId, role, addMember), managerHint);

        VBox createAccount = card("Create Workspace Account");
        TextField fullName = input("Full name");
        TextField email = input("Email");
        PasswordField temporaryPassword = new PasswordField();
        temporaryPassword.setPromptText("Temporary password (10+ characters)");
        ComboBox<String> globalRole = new ComboBox<>(
            FXCollections.observableArrayList("USER", "ADMIN"));
        globalRole.getSelectionModel().select("USER");

        TableView<UserAccount> usersTable = table(List.of(),
            col("ID", user -> Long.toString(user.userId())),
            col("Name", UserAccount::fullName),
            col("Email", UserAccount::email),
            col("Global Role", UserAccount::globalRole),
            col("Status", UserAccount::accountStatus));

        if (service.user().isAdmin()) {
            account.setItems(FXCollections.observableArrayList(loadUsers()));
            usersTable.setItems(FXCollections.observableArrayList(loadUsers()));
            createAccount.getChildren().addAll(
                row(fullName, email),
                row(temporaryPassword, globalRole, button("Create Account", () -> {
                    service.createUser(fullName.getText(), email.getText(),
                        temporaryPassword.getText().toCharArray(), globalRole.getValue());
                    fullName.clear();
                    email.clear();
                    temporaryPassword.clear();
                    List<UserAccount> refreshed = loadUsers();
                    account.setItems(FXCollections.observableArrayList(refreshed));
                    usersTable.setItems(FXCollections.observableArrayList(refreshed));
                }))
            );
            root.getChildren().addAll(createAccount, cardWithContent("Workspace Accounts", usersTable));
        } else {
            account.setManaged(false);
            account.setVisible(false);
            createAccount.setManaged(false);
            createAccount.setVisible(false);
            usersTable.setManaged(false);
            usersTable.setVisible(false);
        }

        project.setOnAction(event -> {
            if (project.getValue() != null) {
                safe(() -> {
                    refreshMembers.run();
                    boolean canManage = service.canManageMembers(projectId(project));
                    memberId.setDisable(!canManage || service.user().isAdmin());
                    account.setDisable(!canManage);
                    role.setDisable(!canManage);
                    addMember.setDisable(!canManage);
                });
            }
        });

        if (project.getValue() != null) {
            safe(() -> {
                refreshMembers.run();
                boolean canManage = service.canManageMembers(projectId(project));
                memberId.setDisable(!canManage || service.user().isAdmin());
                account.setDisable(!canManage);
                role.setDisable(!canManage);
                addMember.setDisable(!canManage);
            });
        }

        root.getChildren().addAll(membership, cardWithContent("Project Members", members));
        return root;
    }

    private Node settingsPage() {
        SessionUser user = service.user();
        VBox root = page("Settings", "Review your account details and manage your sign-in security.");

        VBox profile = card("Account Profile");
        profile.getChildren().addAll(
            profileRow("Full Name", user.fullName()),
            profileRow("Email Address", user.email()),
            profileRow("Global Role", user.globalRole()),
            profileRow("User ID", Long.toString(user.userId()))
        );

        PasswordField current = new PasswordField();
        current.setPromptText("Current password");
        PasswordField next = new PasswordField();
        next.setPromptText("New password (10+ characters)");
        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Confirm new password");

        VBox security = card("Change Password");
        Label securityNote = new Label("Your password is stored as a PBKDF2-SHA256 hash. Use at least 10 characters.");
        securityNote.getStyleClass().add("helper-text");
        securityNote.setWrapText(true);
        security.getChildren().addAll(
            row(current),
            row(next, confirm),
            securityNote,
            button("Update Password", () -> {
                if (!next.getText().equals(confirm.getText())) {
                    throw new IllegalArgumentException("The new passwords do not match.");
                }
                service.changePassword(current.getText().toCharArray(), next.getText().toCharArray());
                current.clear();
                next.clear();
                confirm.clear();
                showInfo("Security", "Your password has been updated.");
            })
        );

        VBox application = card("Application & Database");
        application.getChildren().addAll(
            profileRow("Desktop UI", "JavaFX 21"),
            profileRow("Data Access", "JDBC / MySQL Connector"),
            profileRow("Database", "testforge"),
            profileRow("Local Configuration", System.getProperty("user.home") + "/.testforge/config.properties")
        );

        root.getChildren().addAll(profile, security, application);
        return root;
    }

    private HBox profileRow(String label, String value) {
        Label name = new Label(label);
        name.getStyleClass().add("profile-key");
        Label data = new Label(value == null ? "—" : value);
        data.getStyleClass().add("profile-value");
        HBox row = new HBox(14, name, data);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
