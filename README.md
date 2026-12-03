# TESTFORGE

**Software testing management system — JavaFX + MySQL project.**

## Repository status

This repository currently contains the approved project documentation, architecture, requirements, team allocation, data-structure plan, V-Model test strategy, ERD and visual design references.

The implementation source code is not yet committed to this repository. A locally built source bundle is delivered separately in this conversation; do not treat the earlier incomplete archive or the legacy SQL Server script as the application source.

## Active architecture decision

`JavaFX (FXML/CSS) → Controller → Service → DAO (JDBC) → MySQL`

The current implementation direction is a Java desktop application using Java 21, JavaFX, JDBC and MySQL. The older handbook inside the ZIP describes a Spring Boot / Thymeleaf web prototype and is retained only as historical requirements reference.

## Database warning

The file named `database` in the repository root is a legacy Microsoft SQL Server / T-SQL script. It is not the active MySQL schema for the JavaFX application. Use only the MySQL schema supplied with the separately delivered source bundle after reviewing it against the team's final ERD.

## Key documents

- [Architecture](ARCHITECTURE.md)
- [Requirements](docs/01-requirements.md)
- [Database design](docs/03-database-design.md)
- [Data structures](docs/04-data-structures.md)
- [V-Model testing strategy](docs/05-v-model-testing.md)
- [Team allocation](docs/06-team-allocation.md)
- [Development workflow](docs/07-development-workflow.md)

## Design references

The existing dashboard, projects and test-case mockups are retained as UI references. Their sample counts and historical dates are illustrative only.