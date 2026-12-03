# TESTFORGE

TestForge is a Java-based software test management platform for QA Engineers, Developers, and Project Managers. It manages the quality workflow from requirement definition through test design, execution, defect reporting, review, and release visibility.

## Product goal

Provide one traceable workspace where a team can answer:
- What must the product do?
- Which design and test cases verify each requirement?
- What was executed, by whom, and in which environment?
- Which defects were found, how severe are they, and what is their current status?
- What is the current quality and coverage picture?

## Core roles

- Project Manager: creates projects, manages membership, assigns work, reviews progress, and views quality reports.
- QA Engineer: manages test suites and cases, prepares cycles, executes tests, records actual results, and reports defects.
- Developer: reviews assigned defects, records investigation and fix status, and links fixes to affected tests.
- Platform Administrator: manages accounts, roles, and platform configuration.

Authorization must be enforced by the service layer. Hiding a button in the desktop client is not a security control.

## MVP capabilities

1. Authentication and role-based access control.
2. Project workspace, membership, and requirement register.
3. Design artifacts and requirement-to-design traceability.
4. Test suites, test cases, and ordered test steps.
5. Test cycles and executions with Pass, Fail, Blocked, and Not Run outcomes.
6. Defect reporting linked to failed executions.
7. Traceability and impact analysis across requirements, design, test cases, executions, and defects.
8. Project quality dashboard and audit history.

Automated browser execution, CI integrations, external issue trackers, and advanced analytics are later enhancements, not MVP blockers.

## Technology direction

- Java 25 LTS
- JavaFX 25 desktop client
- Spring Boot REST API
- MySQL with InnoDB and JDBC-based repositories
- Maven multi-module build
- JUnit, Mockito, Testcontainers, and TestFX for verification

The application code, desktop client, backend, and automated tests are Java. FXML/CSS are presentation resources and SQL is the database definition language.

## Architecture modules

- testforge-domain: domain objects, value objects, enums, and domain rules.
- testforge-datastructures: educational custom data structures used by real workflows.
- testforge-persistence: JDBC repositories, transaction boundaries, and database migrations.
- testforge-application: use cases, validation, authorization policies, and orchestration.
- testforge-api: Spring Boot REST controllers, DTOs, validation, and exception mapping.
- testforge-desktop: JavaFX screens, view models/controllers, and API client.

## Design documents

- [Project charter](docs/00-project-charter.md)
- [Requirements and use cases](docs/01-requirements.md)
- [Software architecture](docs/02-architecture.md)
- [Database design](docs/03-database-design.md)
- [Proposed initial SQL schema](docs/sql/001_initial_schema.sql)
- [Data structures design](docs/04-data-structures.md)
- [V-Model and test strategy](docs/05-v-model-and-test-strategy.md)
- [Requirements traceability matrix](docs/06-traceability-matrix.md)
- [Team plan and delivery gates](docs/07-team-and-delivery-plan.md)
- [Jira backlog proposal](docs/08-jira-backlog.md)
- [Architecture diagram](docs/diagrams/testforge-architecture.mmd)
- [ERD diagram](docs/diagrams/testforge-erd.mmd)
- [V-Model diagram](docs/diagrams/v-model.mmd)

## Important baseline note

The repository already contains a documentation archive named TestForge_Documentation_Package (2).zip. It includes an existing handbook, database SQL, ERD images, and process/use-case diagrams. This branch adds a structured architecture proposal; it does not claim that the proposed schema has already been reconciled with the archive. Before implementation or merging, compare the current ERD and SQL in that archive with docs/03-database-design.md and docs/sql/001_initial_schema.sql. Preserve valid existing decisions and record any migration rather than silently replacing them.

## Delivery rule

Follow the V-Model: baseline requirements and acceptance criteria before implementation; define system, integration, and unit tests while their matching design levels are being produced; keep a traceability link from each requirement to its verification evidence.