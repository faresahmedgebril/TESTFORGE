/* TestForge schema for Microsoft SQL Server (T-SQL)
   Run this script in SQL Server Management Studio (SSMS).
   It creates the database if needed, then creates the schema objects.
   The first ADMIN account should be created by the application bootstrap;
   never store plain-text passwords.
*/

IF DB_ID(N'testforge') IS NULL
    CREATE DATABASE testforge;
GO
USE testforge;
GO

IF OBJECT_ID(N'dbo.users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        user_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        full_name NVARCHAR(120) NOT NULL,
        email NVARCHAR(190) NOT NULL UNIQUE,
        password_hash NVARCHAR(255) NOT NULL,
        global_role NVARCHAR(10) NOT NULL CONSTRAINT df_users_global_role DEFAULT N'USER'
            CONSTRAINT chk_users_global_role CHECK (global_role IN (N'ADMIN',N'USER')),
        account_status NVARCHAR(10) NOT NULL CONSTRAINT df_users_status DEFAULT N'ACTIVE'
            CONSTRAINT chk_users_status CHECK (account_status IN (N'ACTIVE',N'DISABLED')),
        created_at DATETIME2 NOT NULL CONSTRAINT df_users_created DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL CONSTRAINT df_users_updated DEFAULT SYSDATETIME()
    );
END;
GO

IF OBJECT_ID(N'dbo.projects', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.projects (
        project_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        project_key NVARCHAR(20) NOT NULL UNIQUE,
        name NVARCHAR(160) NOT NULL,
        description NVARCHAR(MAX) NULL,
        project_status NVARCHAR(20) NOT NULL CONSTRAINT df_projects_status DEFAULT N'ACTIVE'
            CONSTRAINT chk_projects_status CHECK (project_status IN (N'ACTIVE',N'ON_HOLD',N'COMPLETED',N'ARCHIVED')),
        start_date DATE NULL,
        target_end_date DATE NULL,
        created_by BIGINT NOT NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_projects_created DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL CONSTRAINT df_projects_updated DEFAULT SYSDATETIME(),
        CONSTRAINT fk_projects_creator FOREIGN KEY (created_by) REFERENCES dbo.users(user_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.project_members', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.project_members (
        project_id BIGINT NOT NULL,
        user_id BIGINT NOT NULL,
        project_role NVARCHAR(20) NOT NULL CONSTRAINT df_pm_role DEFAULT N'TESTER'
            CONSTRAINT chk_pm_role CHECK (project_role IN (N'PROJECT_MANAGER',N'TESTER',N'VIEWER')),
        joined_at DATETIME2 NOT NULL CONSTRAINT df_pm_joined DEFAULT SYSDATETIME(),
        CONSTRAINT pk_project_members PRIMARY KEY (project_id,user_id),
        CONSTRAINT fk_pm_project FOREIGN KEY (project_id) REFERENCES dbo.projects(project_id) ON DELETE CASCADE,
        CONSTRAINT fk_pm_user FOREIGN KEY (user_id) REFERENCES dbo.users(user_id) ON DELETE CASCADE
    );
END;
GO

IF OBJECT_ID(N'dbo.requirements', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.requirements (
        requirement_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        project_id BIGINT NOT NULL,
        requirement_key NVARCHAR(30) NOT NULL,
        title NVARCHAR(180) NOT NULL,
        description NVARCHAR(MAX) NOT NULL,
        priority NVARCHAR(10) NOT NULL CONSTRAINT df_requirements_priority DEFAULT N'MEDIUM'
            CONSTRAINT chk_requirements_priority CHECK (priority IN (N'CRITICAL',N'HIGH',N'MEDIUM',N'LOW')),
        requirement_status NVARCHAR(20) NOT NULL CONSTRAINT df_requirements_status DEFAULT N'DRAFT'
            CONSTRAINT chk_requirements_status CHECK (requirement_status IN (N'DRAFT',N'APPROVED',N'IMPLEMENTED',N'VERIFIED',N'REJECTED')),
        created_by BIGINT NOT NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_requirements_created DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL CONSTRAINT df_requirements_updated DEFAULT SYSDATETIME(),
        CONSTRAINT uq_requirement_project_key UNIQUE (project_id,requirement_key),
        CONSTRAINT fk_requirements_project FOREIGN KEY (project_id) REFERENCES dbo.projects(project_id) ON DELETE CASCADE,
        CONSTRAINT fk_requirements_creator FOREIGN KEY (created_by) REFERENCES dbo.users(user_id)
    );
    CREATE INDEX idx_requirements_project_status ON dbo.requirements(project_id,requirement_status);
END;
GO

IF OBJECT_ID(N'dbo.test_suites', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.test_suites (
        suite_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        project_id BIGINT NOT NULL,
        parent_suite_id BIGINT NULL,
        name NVARCHAR(140) NOT NULL,
        description NVARCHAR(MAX) NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_suites_created DEFAULT SYSDATETIME(),
        CONSTRAINT uq_suite_project_name UNIQUE(project_id,name),
        CONSTRAINT fk_suites_project FOREIGN KEY (project_id) REFERENCES dbo.projects(project_id) ON DELETE CASCADE,
        CONSTRAINT fk_suites_parent FOREIGN KEY (parent_suite_id) REFERENCES dbo.test_suites(suite_id) ON DELETE SET NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.test_cases', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.test_cases (
        test_case_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        project_id BIGINT NOT NULL,
        suite_id BIGINT NULL,
        case_key NVARCHAR(30) NOT NULL,
        title NVARCHAR(180) NOT NULL,
        preconditions NVARCHAR(MAX) NULL,
        expected_result NVARCHAR(MAX) NOT NULL,
        priority NVARCHAR(10) NOT NULL CONSTRAINT df_cases_priority DEFAULT N'MEDIUM'
            CONSTRAINT chk_cases_priority CHECK (priority IN (N'CRITICAL',N'HIGH',N'MEDIUM',N'LOW')),
        case_status NVARCHAR(12) NOT NULL CONSTRAINT df_cases_status DEFAULT N'DRAFT'
            CONSTRAINT chk_cases_status CHECK (case_status IN (N'DRAFT',N'READY',N'DEPRECATED')),
        created_by BIGINT NOT NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_cases_created DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL CONSTRAINT df_cases_updated DEFAULT SYSDATETIME(),
        CONSTRAINT uq_case_project_key UNIQUE(project_id,case_key),
        CONSTRAINT fk_cases_project FOREIGN KEY (project_id) REFERENCES dbo.projects(project_id) ON DELETE CASCADE,
        CONSTRAINT fk_cases_suite FOREIGN KEY (suite_id) REFERENCES dbo.test_suites(suite_id) ON DELETE SET NULL,
        CONSTRAINT fk_cases_creator FOREIGN KEY (created_by) REFERENCES dbo.users(user_id)
    );
    CREATE INDEX idx_cases_project_status ON dbo.test_cases(project_id,case_status);
END;
GO

IF OBJECT_ID(N'dbo.test_case_steps', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.test_case_steps (
        step_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        test_case_id BIGINT NOT NULL,
        step_order INT NOT NULL,
        step_action NVARCHAR(MAX) NOT NULL,
        test_data NVARCHAR(MAX) NULL,
        expected_step_result NVARCHAR(MAX) NULL,
        CONSTRAINT uq_test_case_step_order UNIQUE(test_case_id,step_order),
        CONSTRAINT chk_step_order_positive CHECK (step_order > 0),
        CONSTRAINT fk_steps_test_case FOREIGN KEY (test_case_id) REFERENCES dbo.test_cases(test_case_id) ON DELETE CASCADE
    );
END;
GO

IF OBJECT_ID(N'dbo.requirement_test_cases', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.requirement_test_cases (
        requirement_id BIGINT NOT NULL,
        test_case_id BIGINT NOT NULL,
        linked_at DATETIME2 NOT NULL CONSTRAINT df_rtc_linked DEFAULT SYSDATETIME(),
        CONSTRAINT pk_requirement_test_cases PRIMARY KEY(requirement_id,test_case_id),
        CONSTRAINT fk_rtc_requirement FOREIGN KEY (requirement_id) REFERENCES dbo.requirements(requirement_id) ON DELETE CASCADE,
        /* SQL Server disallows multiple cascading paths from projects through
           both requirements and test cases into this link table. */
        CONSTRAINT fk_rtc_case FOREIGN KEY (test_case_id) REFERENCES dbo.test_cases(test_case_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.test_runs', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.test_runs (
        test_run_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        project_id BIGINT NOT NULL,
        run_code NVARCHAR(30) NOT NULL,
        name NVARCHAR(160) NOT NULL,
        environment NVARCHAR(80) NOT NULL,
        build_version NVARCHAR(80) NULL,
        run_status NVARCHAR(15) NOT NULL CONSTRAINT df_runs_status DEFAULT N'PLANNED'
            CONSTRAINT chk_runs_status CHECK (run_status IN (N'PLANNED',N'IN_PROGRESS',N'COMPLETED',N'CANCELLED')),
        started_by BIGINT NOT NULL,
        planned_at DATETIME2 NULL,
        started_at DATETIME2 NULL,
        completed_at DATETIME2 NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_runs_created DEFAULT SYSDATETIME(),
        CONSTRAINT uq_run_project_code UNIQUE(project_id,run_code),
        CONSTRAINT fk_runs_project FOREIGN KEY (project_id) REFERENCES dbo.projects(project_id) ON DELETE CASCADE,
        CONSTRAINT fk_runs_starter FOREIGN KEY (started_by) REFERENCES dbo.users(user_id)
    );
    CREATE INDEX idx_runs_project_status ON dbo.test_runs(project_id,run_status);
END;
GO

IF OBJECT_ID(N'dbo.test_run_cases', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.test_run_cases (
        run_case_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        test_run_id BIGINT NOT NULL,
        test_case_id BIGINT NOT NULL,
        assigned_to BIGINT NULL,
        executed_by BIGINT NULL,
        result NVARCHAR(10) NOT NULL CONSTRAINT df_run_cases_result DEFAULT N'NOT_RUN'
            CONSTRAINT chk_run_cases_result CHECK (result IN (N'NOT_RUN',N'PASS',N'FAIL',N'BLOCKED')),
        actual_result NVARCHAR(MAX) NULL,
        execution_notes NVARCHAR(MAX) NULL,
        executed_at DATETIME2 NULL,
        CONSTRAINT uq_run_case UNIQUE(test_run_id,test_case_id),
        CONSTRAINT fk_run_cases_run FOREIGN KEY (test_run_id) REFERENCES dbo.test_runs(test_run_id) ON DELETE CASCADE,
        CONSTRAINT fk_run_cases_case FOREIGN KEY (test_case_id) REFERENCES dbo.test_cases(test_case_id),
        CONSTRAINT fk_run_cases_assignee FOREIGN KEY (assigned_to) REFERENCES dbo.users(user_id) ON DELETE SET NULL,
        CONSTRAINT fk_run_cases_executor FOREIGN KEY (executed_by) REFERENCES dbo.users(user_id) ON DELETE SET NULL
    );
    CREATE INDEX idx_run_cases_result ON dbo.test_run_cases(test_run_id,result);
END;
GO

IF OBJECT_ID(N'dbo.defects', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.defects (
        defect_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        project_id BIGINT NOT NULL,
        defect_key NVARCHAR(30) NOT NULL,
        source_run_case_id BIGINT NULL,
        title NVARCHAR(180) NOT NULL,
        description NVARCHAR(MAX) NOT NULL,
        steps_to_reproduce NVARCHAR(MAX) NOT NULL,
        expected_result NVARCHAR(MAX) NULL,
        actual_result NVARCHAR(MAX) NULL,
        severity NVARCHAR(10) NOT NULL CONSTRAINT df_defects_severity DEFAULT N'MEDIUM'
            CONSTRAINT chk_defects_severity CHECK (severity IN (N'CRITICAL',N'HIGH',N'MEDIUM',N'LOW')),
        priority NVARCHAR(10) NOT NULL CONSTRAINT df_defects_priority DEFAULT N'MEDIUM'
            CONSTRAINT chk_defects_priority CHECK (priority IN (N'URGENT',N'HIGH',N'MEDIUM',N'LOW')),
        defect_status NVARCHAR(15) NOT NULL CONSTRAINT df_defects_status DEFAULT N'NEW'
            CONSTRAINT chk_defects_status CHECK (defect_status IN (N'NEW',N'CONFIRMED',N'IN_PROGRESS',N'FIXED',N'RETEST',N'CLOSED',N'REOPENED',N'REJECTED')),
        environment NVARCHAR(80) NULL,
        reported_by BIGINT NOT NULL,
        assigned_to BIGINT NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_defects_created DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL CONSTRAINT df_defects_updated DEFAULT SYSDATETIME(),
        CONSTRAINT uq_defect_project_key UNIQUE(project_id,defect_key),
        CONSTRAINT fk_defects_project FOREIGN KEY (project_id) REFERENCES dbo.projects(project_id) ON DELETE CASCADE,
        CONSTRAINT fk_defects_source_run_case FOREIGN KEY (source_run_case_id) REFERENCES dbo.test_run_cases(run_case_id) ON DELETE SET NULL,
        CONSTRAINT fk_defects_reporter FOREIGN KEY (reported_by) REFERENCES dbo.users(user_id),
        CONSTRAINT fk_defects_assignee FOREIGN KEY (assigned_to) REFERENCES dbo.users(user_id) ON DELETE SET NULL
    );
    CREATE INDEX idx_defects_project_status ON dbo.defects(project_id,defect_status);
    CREATE INDEX idx_defects_severity ON dbo.defects(project_id,severity);
END;
GO

IF OBJECT_ID(N'dbo.defect_comments', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.defect_comments (
        comment_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        defect_id BIGINT NOT NULL,
        user_id BIGINT NOT NULL,
        body NVARCHAR(MAX) NOT NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_comments_created DEFAULT SYSDATETIME(),
        CONSTRAINT fk_comments_defect FOREIGN KEY (defect_id) REFERENCES dbo.defects(defect_id) ON DELETE CASCADE,
        CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES dbo.users(user_id)
    );
    CREATE INDEX idx_comments_defect_date ON dbo.defect_comments(defect_id,created_at);
END;
GO

IF OBJECT_ID(N'dbo.audit_logs', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.audit_logs (
        audit_log_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        user_id BIGINT NULL,
        action NVARCHAR(60) NOT NULL,
        entity_type NVARCHAR(50) NOT NULL,
        entity_id BIGINT NULL,
        details NVARCHAR(MAX) NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT df_audit_created DEFAULT SYSDATETIME(),
        CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES dbo.users(user_id) ON DELETE SET NULL
    );
    CREATE INDEX idx_audit_entity ON dbo.audit_logs(entity_type,entity_id);
    CREATE INDEX idx_audit_user_date ON dbo.audit_logs(user_id,created_at);
END;
GO

CREATE OR ALTER VIEW dbo.vw_project_execution_summary
AS
SELECT p.project_id, p.project_key, p.name AS project_name,
       COUNT(trc.run_case_id) AS total_run_cases,
       COALESCE(SUM(CASE WHEN trc.result=N'PASS' THEN 1 ELSE 0 END),0) AS passed,
       COALESCE(SUM(CASE WHEN trc.result=N'FAIL' THEN 1 ELSE 0 END),0) AS failed,
       COALESCE(SUM(CASE WHEN trc.result=N'BLOCKED' THEN 1 ELSE 0 END),0) AS blocked,
       COALESCE(SUM(CASE WHEN trc.result=N'NOT_RUN' THEN 1 ELSE 0 END),0) AS not_run,
       SUM(CASE WHEN trc.result IN (N'PASS',N'FAIL',N'BLOCKED') THEN 1 ELSE 0 END) AS total_executed,
       CASE WHEN SUM(CASE WHEN trc.result IN (N'PASS',N'FAIL',N'BLOCKED') THEN 1 ELSE 0 END)=0 THEN 0
            ELSE CAST(ROUND(100.0 * SUM(CASE WHEN trc.result=N'PASS' THEN 1 ELSE 0 END) /
                 NULLIF(SUM(CASE WHEN trc.result IN (N'PASS',N'FAIL',N'BLOCKED') THEN 1 ELSE 0 END),0),1) AS DECIMAL(5,1)) END AS pass_rate
FROM dbo.projects p
LEFT JOIN dbo.test_runs tr ON tr.project_id=p.project_id
LEFT JOIN dbo.test_run_cases trc ON trc.test_run_id=tr.test_run_id
GROUP BY p.project_id,p.project_key,p.name;
GO

CREATE OR ALTER VIEW dbo.vw_open_defects_by_severity
AS
SELECT project_id,severity,COUNT_BIG(*) AS open_count
FROM dbo.defects
WHERE defect_status NOT IN (N'CLOSED',N'REJECTED')
GROUP BY project_id,severity;
GO

CREATE OR ALTER PROCEDURE dbo.sp_project_execution_summary
    @p_project_id BIGINT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT project_id,project_key,project_name,total_run_cases,total_executed,
           passed,failed,blocked,not_run,pass_rate
    FROM dbo.vw_project_execution_summary
    WHERE project_id=@p_project_id;
END;
GO
