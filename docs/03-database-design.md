# 03 — Active SQLite Database Design

## Canonical baseline

The active schema is \`src/main/resources/database/schema-sqlite.sql\`. The database is a local SQLite file created automatically on application startup by \`DatabaseInitializer\`.

Default location: \`~/.testforge/testforge.db\`.

The application does not require MySQL, SQL Server, XAMPP or a running database server.

## Tables

| Table | Purpose |
|---|---|
| users | Login identity, PBKDF2 password hash and global role |
| projects | Project key, name, status, creator and dates |
| project_members | User membership and project role |
| requirements | Project requirements with key, priority and status |
| test_suites | Groups of test cases |
| test_cases | Case metadata, priority, status and expected result |
| test_case_steps | Ordered test actions and step-level expected results |
| requirement_test_cases | Requirement-to-case traceability |
| test_runs | Named execution cycles and environment/build information |
| test_run_cases | Case selection and current execution result per run |
| defects | Bug reports, severity, priority, workflow state and source run-case |
| defect_comments | Discussion history on defects |
| audit_logs | Actor, project, entity, action and timestamp |

Two reporting views support dashboards and summaries:
- \`vw_project_execution_summary\`
- \`vw_open_defects_by_severity\`

SQLite does not provide stored procedures. Equivalent reporting behavior is implemented with views and prepared DAO queries.

## Main relationships

- User 1—many Projects (created_by).
- Users many—many Projects through \`project_members\`.
- Project 1—many Requirements, Test Suites, Test Cases, Test Runs and Defects.
- Test Suite 1—many Test Cases.
- Test Case 1—many Test Case Steps.
- Requirements many—many Test Cases through \`requirement_test_cases\`.
- Test Run 1—many Test Run Cases.
- Defect optionally references one source Test Run Case.
- Defect 1—many Defect Comments.
- Audit records optionally reference an actor and project.

SQLite foreign keys are enabled for every JDBC connection. Check constraints validate role, status, priority and result values.

## Connection ownership

\`DatabaseConfig.getConnection()\` is the only application connection factory. All DAOs use it and therefore connect to the same SQLite file. Connections are opened for an operation and closed with try-with-resources; the app does not keep a global connection open while the user navigates between screens.

## Configuration

The file path can be overridden in \`~/.testforge/config.properties\`:

\`\`\`properties
db.url=jdbc:sqlite:C:/Users/your-user/.testforge/testforge.db
\`\`\`

The \`TESTFORGE_DB_URL\` environment variable or \`-Dtestforge.db.url=jdbc:sqlite:...\` system property may also be used. MySQL and SQL Server JDBC URLs are rejected by this version.

## Existing MySQL data

Switching to SQLite creates a new database file. It does not automatically migrate or delete records from an existing MySQL database. Any records that must be retained need a separate, verified migration.
