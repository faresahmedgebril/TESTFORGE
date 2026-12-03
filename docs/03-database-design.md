# 03 — MySQL Database Design

## Goal
Create a normalized relational database for TESTFORGE. The ERD supplied by the team will be reviewed before the schema is treated as final.

## Proposed main tables

| Table | Purpose |
|---|---|
| users | User account and password hash |
| roles | QA Engineer, Developer, Project Manager, Admin |
| user_roles | User-to-role mapping |
| projects | Project information |
| project_members | Users assigned to projects |
| requirements | Project requirements and acceptance criteria |
| test_suites | Groups of test cases |
| test_cases | Test-case title, preconditions, data, priority and status |
| test_steps | Ordered action and expected-result steps |
| requirement_test_cases | Requirement-to-test-case traceability |
| test_plans | Planned test scope |
| test_plan_cases | Test cases included in each plan |
| test_runs | A specific execution of a test plan |
| test_results | Pass, Fail or Blocked result for a test case in a run |
| defects | Bug report, severity, priority, status, reporter and assignee |
| audit_logs | Important user actions and changes |

## Relationships
- Users ↔ Roles: many-to-many through `user_roles`.
- Users ↔ Projects: many-to-many through `project_members`.
- Project → Requirements, Test Suites, Test Plans and Defects: one-to-many.
- Test Suite → Test Cases: one-to-many.
- Test Case → Test Steps: one-to-many.
- Requirement ↔ Test Case: many-to-many through `requirement_test_cases`.
- Test Plan ↔ Test Case: many-to-many through `test_plan_cases`.
- Test Plan → Test Runs: one-to-many.
- Test Run → Test Results: one-to-many.

## Important rules
- Use primary keys and foreign keys for relationships.
- Use UNIQUE constraints for email, project key and IDs that must be unique inside a project.
- Use a separate table for many-to-many relationships. Do not store lists of IDs in one text column.
- Keep Severity separate from Priority.
- Do not delete execution history when a test case is archived.
- Use transactions when saving a test result and its linked defect.
- Add indexes for foreign keys and frequently searched columns after reviewing queries.
- Use prepared statements for all user-provided values.

## JDBC connection
Use MySQL Connector/J. Local example:

```text
jdbc:mysql://localhost:3306/testforge_db
```

Credentials must be stored locally and excluded from Git.

## ERD status
The diagram in [diagrams/erd.mmd](diagrams/erd.mmd) is an initial proposal, not the approved final ERD. The team's ERD will be reviewed for entities, attributes, cardinalities, primary/foreign keys, normalization and missing constraints before creating the SQL schema.
