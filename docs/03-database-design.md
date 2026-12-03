# 03 — Active MySQL Database Design

## Canonical baseline

The active schema is `database/schema.sql`, and its database name is **`testforge`**. It is designed for MySQL 8.x / InnoDB / utf8mb4. The old root-level SQL Server script has been moved to `archive/database-sqlserver.sql` and is not used by this app.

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

Two reporting views and one stored procedure support dashboards and summaries:
- `vw_project_execution_summary`
- `vw_open_defects_by_severity`
- `sp_project_execution_summary(p_project_id)`

## Main relationships

- User 1—many Projects (created_by).
- Users many—many Projects through `project_members`.
- Project 1—many Requirements, Test Suites, Test Cases, Test Runs and Defects.
- Test Suite 1—many Test Cases.
- Test Case 1—many Test Case Steps.
- Requirements many—many Test Cases through `requirement_test_cases`.
- Test Run 1—many Test Run Cases.
- Defect optionally references one source Test Run Case.
- Defect 1—many Defect Comments.
- Audit records optionally reference an actor and project.

The schema uses foreign keys and unique constraints for persistence-level integrity. Service rules additionally verify that traceability links and failed-run defect links stay within the same project.

## Connection

```text
jdbc:mysql://localhost:3306/testforge?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
```

See [README](../README.md) for schema setup and least-privilege account configuration.

## Reconciliation note

Older draft documents described a different model with `roles`, `user_roles`, `test_plans` and `test_results`, and also used the database name `testforge_db`. Those are not tables in the approved 13-table baseline and must not be used by application DAOs. The approved database name is `testforge`.
