package com.testforge.dao;

import com.testforge.config.DatabaseConfig;
import com.testforge.config.DatabaseInitializer;
import com.testforge.model.ProjectSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlitePersistenceIntegrationTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void persistsTestingWorkflowAndBuildsReports() throws Exception {
        String previousUrl = System.getProperty("testforge.db.url");
        Path databaseFile = temporaryDirectory.resolve("testforge-test.db");
        System.setProperty("testforge.db.url",
                "jdbc:sqlite:" + databaseFile.toAbsolutePath());

        try {
            DatabaseInitializer.initialize();

            UserDAO users = new UserDAO();
            ProjectDAO projects = new ProjectDAO();
            RequirementDAO requirements = new RequirementDAO();
            TestCaseDAO testCases = new TestCaseDAO();
            TestRunDAO runs = new TestRunDAO();
            DefectDAO defects = new DefectDAO();
            ReportDAO reports = new ReportDAO();
            AuditDAO audit = new AuditDAO();

            long userId = users.createFirstAdmin(
                    "Integration Tester",
                    "integration@testforge.local",
                    "test-hash"
            );

            long projectId = projects.create(
                    "SQLITE-IT",
                    "SQLite Integration Project",
                    "Temporary integration test project",
                    userId
            );

            long requirementId = requirements.create(
                    projectId,
                    "REQ-LOGIN",
                    "Login validation",
                    "Invalid credentials must be rejected.",
                    "HIGH",
                    userId
            );

            long caseId = testCases.create(
                    projectId,
                    "TC-LOGIN-01",
                    "Reject invalid password",
                    "A user account exists.",
                    "The login attempt is rejected.",
                    "CRITICAL",
                    "Submit an incorrect password",
                    "wrong-password",
                    requirementId,
                    userId
            );

            long runId = runs.create(
                    projectId,
                    "RUN-SQLITE-01",
                    "Login smoke test",
                    "CI",
                    "1.0",
                    userId
            );

            long runCaseId = runs.addCase(runId, caseId);
            runs.recordResult(runCaseId, runId, "FAIL",
                    "The application accepted invalid credentials.",
                    "The login validation did not reject the supplied password.",
                    userId);

            long defectId = defects.create(
                    projectId,
                    "BUG-LOGIN-01",
                    runCaseId,
                    "Invalid password is accepted",
                    "Authentication validation failed.",
                    "1. Open the login page. 2. Enter invalid credentials. 3. Submit.",
                    "The login attempt is rejected.",
                    "The application accepts the login attempt.",
                    "HIGH",
                    "HIGH",
                    "CI",
                    userId
            );

            defects.addComment(defectId, userId,
                    "Reproduced by SQLite integration test.");
            audit.log(userId, projectId, "DEFECT", defectId, "CREATE");

            ProjectSummary summary = reports.summary(projectId);
            assertEquals(1, summary.total());
            assertEquals(0, summary.passed());
            assertEquals(1, summary.failed());
            assertEquals(0, summary.blocked());
            assertEquals(0, summary.notRun());
            assertEquals(1, summary.openDefects());
            assertEquals(0.0, summary.passRate(), 0.001);

            try (Connection connection = DatabaseConfig.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT COUNT(*) FROM requirement_test_cases WHERE requirement_id = ?")) {
                statement.setLong(1, requirementId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    assertTrue(resultSet.next());
                    assertEquals(1, resultSet.getLong(1));
                }
            }

            try (Connection connection = DatabaseConfig.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT COUNT(*) FROM defect_comments WHERE defect_id = ?")) {
                statement.setLong(1, defectId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    assertTrue(resultSet.next());
                    assertEquals(1, resultSet.getLong(1));
                }
            }

            try (Connection connection = DatabaseConfig.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("PRAGMA foreign_key_check")) {
                assertTrue(!resultSet.next(),
                        "SQLite foreign-key constraints must remain valid.");
            }
        } finally {
            if (previousUrl == null) {
                System.clearProperty("testforge.db.url");
            } else {
                System.setProperty("testforge.db.url", previousUrl);
            }
        }
    }
}
