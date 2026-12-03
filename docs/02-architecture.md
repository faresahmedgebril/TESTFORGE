# Software Architecture

## 1. Architecture style

Use a modular, layered Java system with a JavaFX desktop client and a Spring Boot REST service. The desktop client must not connect directly to MySQL. All business rules and authorization checks live on the server/application side.

Desktop Client (JavaFX) → REST API (Spring Boot) → Application Services → Domain Rules → JDBC Repositories → MySQL

This keeps the UI replaceable, allows API-level testing, centralizes validation and permissions, and prevents every screen from implementing its own SQL.

## 2. Maven multi-module structure

| Module | Responsibility | Must not contain |
|---|---|---|
| testforge-domain | Domain entities, value objects, enums, invariants, domain interfaces | JavaFX, Spring MVC, SQL |
| testforge-datastructures | Generic custom HashTable, Graph, Heap/PriorityQueue, Stack and algorithm tests | Database access, UI |
| testforge-persistence | JDBC repositories, row mappers, migrations, transaction integration | Screen/controller logic |
| testforge-application | Use cases, DTO-independent commands, validation, policies, orchestration | SQL strings in controllers |
| testforge-api | Spring Boot controllers, request/response DTOs, authentication integration, exception mapping | Direct business rules |
| testforge-desktop | JavaFX screens, FXML, view controllers/view models, REST client | JDBC connections or business SQL |

Dependency direction:
- domain has no dependency on other TestForge modules.
- datastructures is a reusable library and may be used by application.
- persistence depends on domain and application repository interfaces.
- application depends on domain and interfaces, not concrete UI controllers.
- API wires application and persistence.
- desktop communicates with API through HTTP; it does not depend on persistence.

## 3. Proposed package layout

- com.testforge.domain.user
- com.testforge.domain.project
- com.testforge.domain.requirement
- com.testforge.domain.testcase
- com.testforge.domain.execution
- com.testforge.domain.defect
- com.testforge.datastructures.graph
- com.testforge.datastructures.hash
- com.testforge.datastructures.heap
- com.testforge.application.auth
- com.testforge.application.project
- com.testforge.application.requirement
- com.testforge.application.testmanagement
- com.testforge.application.execution
- com.testforge.application.defect
- com.testforge.persistence.jdbc
- com.testforge.api.controller
- com.testforge.api.dto
- com.testforge.desktop.view
- com.testforge.desktop.viewmodel
- com.testforge.desktop.client

## 4. Main components

### Desktop client
- Login view.
- Project selector and project workspace.
- Requirement register and traceability view.
- Test suite/case designer.
- Test cycle and execution workspace.
- Defect list/detail.
- Role-specific dashboards.

### API
- AuthController
- ProjectController
- RequirementController
- DesignArtifactController
- TestSuiteController
- TestCaseController
- TestCycleController
- TestExecutionController
- DefectController
- DashboardController

Controller responsibilities: parse request, validate shape, call a use case, return a response. Controllers must not implement permission logic by checking only the UI role.

### Application services
Use cases should be explicit, such as CreateProject, AddProjectMember, CreateRequirement, LinkRequirementToTestCase, CreateTestCycle, RecordExecution, CreateDefectFromExecution, AssignDefect, and GetProjectQualitySummary.

### Persistence
Define repository interfaces at the domain/application boundary. Implement them with JDBC and parameterized SQL. Use transaction boundaries for multi-row operations, especially project creation, execution recording, defect creation, and mapping updates.

## 5. API contract conventions

- Base path: /api/v1
- JSON request/response bodies.
- Stable resource IDs; human-readable keys are display identifiers, not database primary keys.
- Pagination: page, size, sort with a documented maximum size.
- Validation errors return field name and safe user-facing message.
- Unauthorized requests return 401; authenticated but forbidden operations return 403; missing records return 404; conflicting unique values return 409.
- Never expose password hashes, internal SQL errors, stack traces, or authentication tokens in API responses.

## 6. Security design

- Hash passwords with a recognized password-hashing algorithm and per-password salt.
- Enforce project membership and role policy in application use cases.
- Use PreparedStatement or equivalent parameter binding for every SQL value.
- Validate file/evidence references and avoid trusting arbitrary local paths supplied by a client.
- Keep credentials and signing secrets outside source control.
- Use TLS where the API is deployed beyond localhost.
- Write security-relevant actions to the audit log without storing secrets.

## 7. Error handling and logging

- One API exception mapper converts domain/validation exceptions into stable response codes.
- Logs include correlation/request ID and safe context, but exclude passwords, tokens, and sensitive test data.
- Expected validation or permission failures are not logged as application crashes.
- Database exceptions are translated to safe application errors while the original cause remains in server logs.

## 8. Architectural decision record

| Decision | Choice | Reason | Revisit when |
|---|---|---|---|
| UI | JavaFX desktop | Java-only client; suitable for a focused academic application | A browser client becomes a requirement |
| Server | Spring Boot REST | Clear service boundary and independently testable API | Deployment constraints change |
| Persistence | JDBC repositories | Makes SQL, joins, indexes, and transaction behavior explicit for the DB course | ORM becomes a measured productivity need |
| Database | MySQL/InnoDB proposal | Relational constraints and transactions fit the domain | Reconciliation with existing SQL changes the decision |
| Build | Maven multi-module | Enforces module boundaries and repeatable builds | Team agrees on another build system |

## 9. Integration rule

Before parallel implementation, freeze DTO contracts, repository interfaces, ID/key conventions, error format, status enums, and module dependency direction. Each module must compile independently and participate in a weekly integrated build.