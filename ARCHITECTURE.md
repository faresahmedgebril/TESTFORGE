# TESTFORGE — System Architecture

## 1. Architecture decision

Build TESTFORGE as **one Java desktop application using JavaFX and MySQL**.

The application uses JDBC to read and write data. It does not need a REST API, Spring Boot, microservices, Docker, or a separate backend server for the current project scope.

The goal is a design that is easy for six developers to understand, build, explain, and test.

## 2. High-level architecture

```mermaid
flowchart TD
    U["User"] --> V["JavaFX Views (FXML + CSS)"]
    V --> C["Controllers"]
    C --> S["Services"]
    S --> D["DAO / JDBC"]
    D --> DB[("MySQL Database")]
    M["Model Classes"] -. used by .-> C
    M -. used by .-> S
    M -. used by .-> D
    DS["Custom Data Structures"] -. used by .-> S
```

### What happens when a user clicks Save?

1. The user enters information in a JavaFX screen.
2. The screen's controller reads the input.
3. The controller calls the correct service.
4. The service validates the data and applies the business rule.
5. The service calls a DAO method.
6. The DAO uses JDBC and a prepared statement to run SQL.
7. MySQL saves the data.
8. The service returns a result and the controller updates the screen.

**Important:** a controller never writes SQL. A service never contains SQL. A DAO never decides whether a user is allowed to perform a business action.

## 3. Layers in simple words

| Layer | Responsibility | Example |
|---|---|---|
| View | What the user sees | Login screen, dashboard, test-case form |
| Controller | Handles screen actions | LoginController |
| Service | Applies rules and validates data | TestCaseService |
| DAO | Reads/writes database records | TestCaseDAO |
| Model | Holds application data | TestCase, TestStep, Defect |
| Data Structures | Organizes data in memory | Stack, linked list, queue |
| Database | Stores permanent records | MySQL tables |

## 4. Recommended Java project structure

Keep it as one Maven project. Do not split it into many Maven modules at the start.

```
TESTFORGE/
├── pom.xml
├── README.md
├── ARCHITECTURE.md
├── docs/
│   ├── 01-requirements.md
│   ├── 02-architecture.md
│   ├── 03-database-design.md
│   ├── 04-data-structures.md
│   ├── 05-v-model-testing.md
│   ├── 06-team-allocation.md
│   ├── 07-development-workflow.md
│   ├── 08-code-walkthrough-ar.md
│   └── diagrams/
├── src/
│   ├── main/
│   │   ├── java/com/testforge/
│   │   │   ├── app/             # Application entry point
│   │   │   ├── controller/      # JavaFX screen controllers
│   │   │   ├── model/           # User, Project, TestCase, Defect...
│   │   │   ├── service/         # Business rules
│   │   │   ├── dao/             # JDBC and SQL operations
│   │   │   ├── datastructure/   # Custom data structures
│   │   │   └── util/            # Validation and small helpers
│   │   └── resources/
│   │       ├── fxml/            # JavaFX screens
│   │       ├── css/             # Stylesheets
│   │       └── db/              # SQL migration scripts
│   └── test/
│       └── java/com/testforge/  # JUnit tests
└── .gitignore
```

Add packages only when a real feature needs them. Avoid empty layers and folders created only for appearance.

## 5. Main screens

1. **Login:** username/email and password.
2. **Dashboard:** project summary, execution status, open defects.
3. **Projects:** create project, view modules, manage members.
4. **Requirements:** add requirements and acceptance criteria.
5. **Test Design:** suites, cases, preconditions, test data, ordered steps.
6. **Test Execution:** create a run and record Pass / Fail / Blocked.
7. **Defects:** report, assign, update status, and retest.
8. **Reports:** requirement coverage, execution summary, defect summary.
9. **User Management:** Admin manages accounts and roles.

Build screens in this order: Login → Main Window → Projects/Requirements → Test Design → Execution → Defects → Reports.

## 6. User roles

| Role | Main permissions |
|---|---|
| QA Engineer | Manage test cases, execute tests, report defects |
| Developer | View assigned defects, update defect status, add fix notes |
| Project Manager | Manage projects and members, view quality dashboards |
| Admin | Manage users, roles, and global configuration |

Permissions must be checked in the service layer. Hiding a button is not enough.

## 7. Database connection

Use MySQL Connector/J and JDBC.

- Keep the URL, username, and password in an untracked local configuration file or environment variables.
- Commit only an example configuration with placeholder values.
- Use `PreparedStatement` for all values received from users.
- Use `try-with-resources` to close connections, statements, and result sets.
- Do not keep one global connection open for the entire application.
- Use transactions for operations that save more than one related record.

Example URL:

```text
jdbc:mysql://localhost:3306/testforge_db
```

Never commit actual database credentials.

## 8. Data Structures in the application

| Structure | Real use | Why it belongs there |
|---|---|---|
| Doubly Linked List | Reordering a test case's steps | Supports next/previous traversal and step insertion/removal |
| Stack | Undo history for unsaved step edits | The latest edit is the first one undone (LIFO) |
| Circular Queue | Batch test execution | Executes scheduled cases in order (FIFO) |
| Hash Table | Look up a test case by ID during one run | Fast average lookup in the in-memory batch |
| Binary Heap | Prioritize high-risk/high-priority test cases | Retrieves the next important test efficiently |

Do not use these structures as a replacement for database tables or MySQL indexes. Keep each implementation small and test edge cases.

## 9. Testing approach

- **Unit tests:** model validation, service rules, and data structure methods.
- **DAO/integration tests:** JDBC queries, constraints, and transaction behavior against a test database.
- **System tests:** complete flows through the JavaFX application and MySQL.
- **Acceptance tests:** scenarios based on user requirements.

## 10. Security and reliability rules

- Store password hashes, never plain passwords.
- Validate user input before saving.
- Do not build SQL by concatenating user input.
- Handle database connection errors without crashing the UI.
- Show useful messages to users; keep technical error details in logs.
- Do not allow a Developer to perform Admin-only actions by manually triggering a controller method.
- Keep sample data separate from real project data.

## 11. What we deliberately leave out

To keep the project understandable and finishable, the first version does not include:
- Spring Boot or REST APIs.
- Microservices.
- Cloud deployment.
- Complex dependency injection frameworks.
- ORM frameworks such as Hibernate.
- Advanced caching or message brokers.
- AI functionality.

These are not needed to demonstrate the requested Database, Data Structures, Software Engineering, and Testing concepts.
