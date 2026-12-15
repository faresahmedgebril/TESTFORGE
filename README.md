# TESTFORGE

**A Java desktop application for managing software testing and quality workflows.**

TESTFORGE follows the agreed implementation stack: **Java 21 + JavaFX + FXML/CSS + JDBC + MySQL 8 + Maven + JUnit 5**. It is a single Maven application. It does not use Spring Boot, a REST API, an ORM, or a separate backend service.

## MVP modules

- First-administrator bootstrap and login with salted PBKDF2-HMAC-SHA256 password hashes.
- Project creation and project-member roles.
- Requirements with project-level identifiers and priorities.
- Test suites, test cases, and an initial ordered test-step editor.
- Test runs, priority-based case scheduling, and PASS / FAIL / BLOCKED execution.
- Defect creation and controlled status transitions, comments, and run-case traceability.
- Execution summary and open-defect reporting.
- Five custom data structures with JUnit tests.

## Architecture

`JavaFX View (FXML/CSS) → Controller → Service → DAO (JDBC) → MySQL`

The service layer validates inputs and enforces global/project permissions. DAOs use prepared statements and JDBC transactions. SQL is stored in `database/schema.sql`.

## Requirements

- JDK 21
- Maven 3.9+
- MySQL Server 8.x
- Internet access once, for Maven dependency resolution

## Setup

1. Create the schema:

   ```bash
   mysql -u root -p < database/schema.sql
   ```

2. Create a least-privilege local application account (choose your own password):

   ```sql
   CREATE USER 'testforge_app'@'localhost' IDENTIFIED BY 'choose-a-strong-local-password';
   GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE, SHOW VIEW
     ON testforge.* TO 'testforge_app'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. Set connection values in the operating-system environment, or in `~/.testforge/config.properties`:

   ```properties
   db.url=jdbc:mysql://localhost:3306/testforge?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
   db.user=testforge_app
   db.password=your-local-password
   ```

   Environment variables `TESTFORGE_DB_URL`, `TESTFORGE_DB_USER`, and `TESTFORGE_DB_PASSWORD` take precedence. Do not commit real credentials.

4. Build and test:

   ```bash
   mvn clean verify
   ```

5. Run the desktop app:

   ```bash
   mvn javafx:run
   ```

6. On the first launch, create the first administrator. The admin can create users, create projects, and grant project roles.

## Verification

GitHub Actions builds on JDK 21, applies `database/schema.sql` to a disposable MySQL 8.4 service, runs the JUnit suite and executes a JDBC persistence smoke test across projects, requirements, test cases, runs, defects, reporting views and the stored procedure. The desktop UI still needs a local manual acceptance pass with a real display and your local MySQL configuration.

## Legacy SQL Server script

The original root-level file named `database` was a SQL Server/T-SQL script, not the active MySQL schema. It is retained under `archive/database-sqlserver.sql` for historical reference only. Do not execute it for this application.

## Design references

The dashboard and test-management images in the repository are visual references. Their sample numbers and names are mock data, not preloaded database records. The Cafe Zarda project is unrelated and is not part of TESTFORGE.

## Desktop workspace screens

After sign-in, the JavaFX workspace uses a persistent left navigation and a shared content area. The navigation includes Home, Projects, Requirements, Test Suites, Test Cases, Test Runs, Defects, Reports, Team, and Settings. The search field searches the signed-in user's accessible project records. Test cases can be assigned to a suite in the same project; team membership and account administration respect the existing role checks; Settings allows a signed-in user to change their password.
