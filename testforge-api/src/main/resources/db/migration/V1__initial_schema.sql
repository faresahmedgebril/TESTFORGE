-- TestForge initial relational schema.
-- MySQL 8.x / InnoDB / utf8mb4.
-- Store application timestamps in UTC. Flyway applies this migration automatically.

CREATE TABLE users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE roles (
    role_id BIGINT NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(40) NOT NULL,
    role_name VARCHAR(80) NOT NULL,
    PRIMARY KEY (role_id),
    CONSTRAINT uq_roles_code UNIQUE (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE auth_sessions (
    session_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    refresh_token_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    revoked_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (session_id),
    CONSTRAINT uq_auth_sessions_token UNIQUE (refresh_token_hash),
    CONSTRAINT fk_auth_sessions_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX ix_auth_sessions_user_expiry (user_id, expires_at, revoked_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE projects (
    project_id BIGINT NOT NULL AUTO_INCREMENT,
    project_key VARCHAR(20) NOT NULL,
    name VARCHAR(160) NOT NULL,
    description TEXT NULL,
    owner_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id),
    CONSTRAINT uq_projects_key UNIQUE (project_key),
    CONSTRAINT fk_projects_owner FOREIGN KEY (owner_id) REFERENCES users(user_id),
    CONSTRAINT ck_projects_status CHECK (status IN ('ACTIVE', 'ON_HOLD', 'ARCHIVED')),
    INDEX ix_projects_owner (owner_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE project_members (
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    project_role VARCHAR(20) NOT NULL,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id),
    CONSTRAINT fk_project_members_project FOREIGN KEY (project_id) REFERENCES projects(project_id),
    CONSTRAINT fk_project_members_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT ck_project_members_role CHECK (project_role IN ('MANAGER', 'QA', 'DEVELOPER', 'VIEWER')),
    INDEX ix_project_members_user (user_id, project_role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE requirements (
    requirement_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    requirement_key VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (requirement_id),
    CONSTRAINT uq_requirements_project_key UNIQUE (project_id, requirement_key),
    CONSTRAINT fk_requirements_project FOREIGN KEY (project_id) REFERENCES projects(project_id),
    CONSTRAINT fk_requirements_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
    CONSTRAINT ck_requirements_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT ck_requirements_status CHECK (status IN ('DRAFT', 'APPROVED', 'IMPLEMENTED', 'DEPRECATED')),
    INDEX ix_requirements_project_status (project_id, status, priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE test_suites (
    suite_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    name VARCHAR(160) NOT NULL,
    description TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (suite_id),
    CONSTRAINT fk_test_suites_project FOREIGN KEY (project_id) REFERENCES projects(project_id),
    CONSTRAINT fk_test_suites_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
    INDEX ix_test_suites_project (project_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE test_cases (
    test_case_id BIGINT NOT NULL AUTO_INCREMENT,
    suite_id BIGINT NOT NULL,
    case_key VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    preconditions TEXT NULL,
    test_data TEXT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    test_type VARCHAR(30) NOT NULL DEFAULT 'FUNCTIONAL',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (test_case_id),
    CONSTRAINT uq_test_cases_suite_key UNIQUE (suite_id, case_key),
    CONSTRAINT fk_test_cases_suite FOREIGN KEY (suite_id) REFERENCES test_suites(suite_id),
    CONSTRAINT fk_test_cases_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
    CONSTRAINT ck_test_cases_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    INDEX ix_test_cases_suite_priority (suite_id, priority, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE test_steps (
    step_id BIGINT NOT NULL AUTO_INCREMENT,
    test_case_id BIGINT NOT NULL,
    step_order INT NOT NULL,
    action_text TEXT NOT NULL,
    test_data TEXT NULL,
    expected_result TEXT NOT NULL,
    PRIMARY KEY (step_id),
    CONSTRAINT uq_test_steps_order UNIQUE (test_case_id, step_order),
    CONSTRAINT fk_test_steps_case FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id),
    CONSTRAINT ck_test_steps_order CHECK (step_order > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE requirement_test_cases (
    requirement_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    linked_by BIGINT NOT NULL,
    linked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (requirement_id, test_case_id),
    CONSTRAINT fk_rtc_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(requirement_id),
    CONSTRAINT fk_rtc_test_case FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id),
    CONSTRAINT fk_rtc_linked_by FOREIGN KEY (linked_by) REFERENCES users(user_id),
    INDEX ix_rtc_test_case (test_case_id, requirement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE test_runs (
    test_run_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    run_name VARCHAR(160) NOT NULL,
    environment VARCHAR(100) NOT NULL,
    build_version VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
    started_by BIGINT NOT NULL,
    started_at TIMESTAMP NULL,
    finished_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (test_run_id),
    CONSTRAINT fk_test_runs_project FOREIGN KEY (project_id) REFERENCES projects(project_id),
    CONSTRAINT fk_test_runs_starter FOREIGN KEY (started_by) REFERENCES users(user_id),
    CONSTRAINT ck_test_runs_status CHECK (status IN ('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_test_runs_dates CHECK (finished_at IS NULL OR started_at IS NULL OR finished_at >= started_at),
    INDEX ix_test_runs_project_started (project_id, started_at),
    INDEX ix_test_runs_status (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE test_run_cases (
    test_run_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    execution_order INT NOT NULL,
    current_status VARCHAR(20) NOT NULL DEFAULT 'NOT_RUN',
    PRIMARY KEY (test_run_id, test_case_id),
    CONSTRAINT uq_run_case_order UNIQUE (test_run_id, execution_order),
    CONSTRAINT fk_run_cases_run FOREIGN KEY (test_run_id) REFERENCES test_runs(test_run_id),
    CONSTRAINT fk_run_cases_case FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id),
    CONSTRAINT ck_run_case_order CHECK (execution_order > 0),
    CONSTRAINT ck_run_case_status CHECK (current_status IN ('NOT_RUN', 'PASS', 'FAIL', 'BLOCKED')),
    INDEX ix_run_cases_case (test_case_id, test_run_id),
    INDEX ix_run_cases_status (test_run_id, current_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE test_executions (
    execution_id BIGINT NOT NULL AUTO_INCREMENT,
    test_run_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    attempt_no INT NOT NULL,
    executed_by BIGINT NOT NULL,
    result VARCHAR(20) NOT NULL,
    actual_result TEXT NULL,
    notes TEXT NULL,
    started_at TIMESTAMP NULL,
    finished_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (execution_id),
    CONSTRAINT uq_execution_attempt UNIQUE (test_run_id, test_case_id, attempt_no),
    CONSTRAINT fk_executions_run_case FOREIGN KEY (test_run_id, test_case_id)
        REFERENCES test_run_cases(test_run_id, test_case_id),
    CONSTRAINT fk_executions_executor FOREIGN KEY (executed_by) REFERENCES users(user_id),
    CONSTRAINT ck_execution_attempt CHECK (attempt_no > 0),
    CONSTRAINT ck_execution_result CHECK (result IN ('PASS', 'FAIL', 'BLOCKED')),
    CONSTRAINT ck_execution_dates CHECK (finished_at IS NULL OR started_at IS NULL OR finished_at >= started_at),
    INDEX ix_executions_run_result (test_run_id, result),
    INDEX ix_executions_case (test_case_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE defects (
    defect_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    defect_key VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    steps_to_reproduce TEXT NOT NULL,
    expected_result TEXT NOT NULL,
    actual_result TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    reported_by BIGINT NOT NULL,
    assigned_to BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    PRIMARY KEY (defect_id),
    CONSTRAINT uq_defects_project_key UNIQUE (project_id, defect_key),
    CONSTRAINT fk_defects_project FOREIGN KEY (project_id) REFERENCES projects(project_id),
    CONSTRAINT fk_defects_reporter FOREIGN KEY (reported_by) REFERENCES users(user_id),
    CONSTRAINT fk_defects_assignee FOREIGN KEY (assigned_to) REFERENCES users(user_id),
    CONSTRAINT ck_defects_severity CHECK (severity IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT ck_defects_priority CHECK (priority IN ('HIGHEST', 'HIGH', 'MEDIUM', 'LOW', 'LOWEST')),
    CONSTRAINT ck_defects_status CHECK (status IN ('NEW', 'TRIAGED', 'ASSIGNED', 'IN_PROGRESS', 'FIXED', 'READY_FOR_RETEST', 'VERIFIED', 'CLOSED', 'REOPENED', 'REJECTED', 'DUPLICATE', 'DEFERRED')),
    INDEX ix_defects_project_status_severity (project_id, status, severity),
    INDEX ix_defects_assignee_status (assigned_to, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE defect_executions (
    defect_id BIGINT NOT NULL,
    execution_id BIGINT NOT NULL,
    relationship_type VARCHAR(30) NOT NULL DEFAULT 'FOUND_BY',
    PRIMARY KEY (defect_id, execution_id),
    CONSTRAINT fk_de_defect FOREIGN KEY (defect_id) REFERENCES defects(defect_id),
    CONSTRAINT fk_de_execution FOREIGN KEY (execution_id) REFERENCES test_executions(execution_id),
    CONSTRAINT ck_de_relationship CHECK (relationship_type IN ('FOUND_BY', 'RETESTED_BY', 'RELATED_TO')),
    INDEX ix_de_execution (execution_id, defect_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE defect_comments (
    comment_id BIGINT NOT NULL AUTO_INCREMENT,
    defect_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (comment_id),
    CONSTRAINT fk_defect_comments_defect FOREIGN KEY (defect_id) REFERENCES defects(defect_id),
    CONSTRAINT fk_defect_comments_author FOREIGN KEY (author_id) REFERENCES users(user_id),
    INDEX ix_defect_comments_history (defect_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE attachments (
    attachment_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    uploaded_by BIGINT NOT NULL,
    test_case_id BIGINT NULL,
    execution_id BIGINT NULL,
    defect_id BIGINT NULL,
    storage_key VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    mime_type VARCHAR(120) NOT NULL,
    size_bytes BIGINT NOT NULL,
    checksum_sha256 CHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (attachment_id),
    CONSTRAINT uq_attachments_storage_key UNIQUE (storage_key),
    CONSTRAINT fk_attachments_project FOREIGN KEY (project_id) REFERENCES projects(project_id),
    CONSTRAINT fk_attachments_uploader FOREIGN KEY (uploaded_by) REFERENCES users(user_id),
    CONSTRAINT fk_attachments_case FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id),
    CONSTRAINT fk_attachments_execution FOREIGN KEY (execution_id) REFERENCES test_executions(execution_id),
    CONSTRAINT fk_attachments_defect FOREIGN KEY (defect_id) REFERENCES defects(defect_id),
    CONSTRAINT ck_attachments_size CHECK (size_bytes > 0),
    CONSTRAINT ck_attachments_owner CHECK (
        (test_case_id IS NOT NULL AND execution_id IS NULL AND defect_id IS NULL) OR
        (test_case_id IS NULL AND execution_id IS NOT NULL AND defect_id IS NULL) OR
        (test_case_id IS NULL AND execution_id IS NULL AND defect_id IS NOT NULL)
    ),
    INDEX ix_attachments_project (project_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_logs (
    audit_id BIGINT NOT NULL AUTO_INCREMENT,
    actor_id BIGINT NULL,
    project_id BIGINT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(60) NOT NULL,
    before_json JSON NULL,
    after_json JSON NULL,
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (audit_id),
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES users(user_id),
    CONSTRAINT fk_audit_project FOREIGN KEY (project_id) REFERENCES projects(project_id),
    INDEX ix_audit_project_time (project_id, occurred_at),
    INDEX ix_audit_entity (entity_type, entity_id, occurred_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
