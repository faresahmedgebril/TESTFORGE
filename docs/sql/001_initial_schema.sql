-- TESTFORGE proposed initial schema.
-- Draft only: reconcile with the existing database SQL and ERD archive before use.
-- Target: MySQL 8.x / InnoDB / utf8mb4.
-- Apply only to a new development database after review.

CREATE TABLE role (
    role_id BIGINT NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(40) NOT NULL,
    role_name VARCHAR(80) NOT NULL,
    PRIMARY KEY (role_id),
    UNIQUE KEY uq_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE permission (
    permission_id BIGINT NOT NULL AUTO_INCREMENT,
    permission_code VARCHAR(80) NOT NULL,
    description VARCHAR(255) NULL,
    PRIMARY KEY (permission_id),
    UNIQUE KEY uq_permission_code (permission_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE app_user (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_app_user_username (username),
    UNIQUE KEY uq_app_user_email (email),
    CONSTRAINT chk_app_user_status CHECK (account_status IN ('ACTIVE', 'DISABLED', 'LOCKED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES role(role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE role_permission (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES role(role_id),
    CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES permission(permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE project (
    project_id BIGINT NOT NULL AUTO_INCREMENT,
    project_key VARCHAR(20) NOT NULL,
    project_name VARCHAR(140) NOT NULL,
    description TEXT NULL,
    project_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id),
    UNIQUE KEY uq_project_key (project_key),
    CONSTRAINT fk_project_creator FOREIGN KEY (created_by) REFERENCES app_user(user_id),
    CONSTRAINT chk_project_status CHECK (project_status IN ('ACTIVE', 'ON_HOLD', 'COMPLETED', 'ARCHIVED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE project_member (
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    membership_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id, role_id),
    KEY ix_project_member_user (user_id),
    CONSTRAINT fk_project_member_project FOREIGN KEY (project_id) REFERENCES project(project_id),
    CONSTRAINT fk_project_member_user FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    CONSTRAINT fk_project_member_role FOREIGN KEY (role_id) REFERENCES role(role_id),
    CONSTRAINT chk_project_member_status CHECK (membership_status IN ('ACTIVE', 'SUSPENDED', 'REMOVED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE requirement (
    requirement_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    requirement_key VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    requirement_type VARCHAR(30) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    requirement_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    version_no INT NOT NULL DEFAULT 1,
    owner_user_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (requirement_id),
    UNIQUE KEY uq_requirement_project_key (project_id, requirement_key),
    KEY ix_requirement_project_status (project_id, requirement_status),
    CONSTRAINT fk_requirement_project FOREIGN KEY (project_id) REFERENCES project(project_id),
    CONSTRAINT fk_requirement_owner FOREIGN KEY (owner_user_id) REFERENCES app_user(user_id),
    CONSTRAINT chk_requirement_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_requirement_version CHECK (version_no >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE design_artifact (
    design_artifact_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    artifact_key VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    artifact_type VARCHAR(40) NOT NULL,
    description TEXT NULL,
    version_no INT NOT NULL DEFAULT 1,
    artifact_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (design_artifact_id),
    UNIQUE KEY uq_design_project_key (project_id, artifact_key),
    CONSTRAINT fk_design_project FOREIGN KEY (project_id) REFERENCES project(project_id),
    CONSTRAINT fk_design_creator FOREIGN KEY (created_by) REFERENCES app_user(user_id),
    CONSTRAINT chk_design_version CHECK (version_no >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE requirement_design (
    requirement_id BIGINT NOT NULL,
    design_artifact_id BIGINT NOT NULL,
    link_type VARCHAR(30) NOT NULL DEFAULT 'REFINES',
    PRIMARY KEY (requirement_id, design_artifact_id),
    CONSTRAINT fk_req_design_requirement FOREIGN KEY (requirement_id) REFERENCES requirement(requirement_id),
    CONSTRAINT fk_req_design_artifact FOREIGN KEY (design_artifact_id) REFERENCES design_artifact(design_artifact_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE test_suite (
    test_suite_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    suite_key VARCHAR(30) NOT NULL,
    suite_name VARCHAR(160) NOT NULL,
    description TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (test_suite_id),
    UNIQUE KEY uq_suite_project_key (project_id, suite_key),
    CONSTRAINT fk_suite_project FOREIGN KEY (project_id) REFERENCES project(project_id),
    CONSTRAINT fk_suite_creator FOREIGN KEY (created_by) REFERENCES app_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE test_case (
    test_case_id BIGINT NOT NULL AUTO_INCREMENT,
    test_suite_id BIGINT NOT NULL,
    case_key VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    preconditions TEXT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    case_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    version_no INT NOT NULL DEFAULT 1,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (test_case_id),
    UNIQUE KEY uq_case_suite_key (test_suite_id, case_key),
    KEY ix_test_case_priority (priority),
    CONSTRAINT fk_test_case_suite FOREIGN KEY (test_suite_id) REFERENCES test_suite(test_suite_id),
    CONSTRAINT fk_test_case_creator FOREIGN KEY (created_by) REFERENCES app_user(user_id),
    CONSTRAINT chk_test_case_version CHECK (version_no >= 1),
    CONSTRAINT chk_test_case_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE test_step (
    test_step_id BIGINT NOT NULL AUTO_INCREMENT,
    test_case_id BIGINT NOT NULL,
    step_order INT NOT NULL,
    action_text TEXT NOT NULL,
    test_data TEXT NULL,
    expected_result TEXT NOT NULL,
    PRIMARY KEY (test_step_id),
    UNIQUE KEY uq_test_step_order (test_case_id, step_order),
    CONSTRAINT fk_test_step_case FOREIGN KEY (test_case_id) REFERENCES test_case(test_case_id) ON DELETE CASCADE,
    CONSTRAINT chk_test_step_order CHECK (step_order >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE requirement_test_case (
    requirement_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    coverage_type VARCHAR(20) NOT NULL DEFAULT 'VERIFIES',
    PRIMARY KEY (requirement_id, test_case_id),
    CONSTRAINT fk_req_case_requirement FOREIGN KEY (requirement_id) REFERENCES requirement(requirement_id),
    CONSTRAINT fk_req_case_test_case FOREIGN KEY (test_case_id) REFERENCES test_case(test_case_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE test_cycle (
    test_cycle_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    cycle_key VARCHAR(30) NOT NULL,
    cycle_name VARCHAR(160) NOT NULL,
    cycle_status VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
    planned_start DATE NULL,
    planned_end DATE NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (test_cycle_id),
    UNIQUE KEY uq_cycle_project_key (project_id, cycle_key),
    KEY ix_cycle_project_status (project_id, cycle_status),
    CONSTRAINT fk_cycle_project FOREIGN KEY (project_id) REFERENCES project(project_id),
    CONSTRAINT fk_cycle_creator FOREIGN KEY (created_by) REFERENCES app_user(user_id),
    CONSTRAINT chk_cycle_dates CHECK (planned_end IS NULL OR planned_start IS NULL OR planned_end >= planned_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE test_execution (
    test_execution_id BIGINT NOT NULL AUTO_INCREMENT,
    test_cycle_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    test_case_version INT NOT NULL,
    assigned_to BIGINT NULL,
    executed_by BIGINT NULL,
    result VARCHAR(20) NOT NULL DEFAULT 'NOT_RUN',
    actual_result TEXT NULL,
    environment VARCHAR(200) NULL,
    build_version VARCHAR(80) NULL,
    notes TEXT NULL,
    started_at DATETIME NULL,
    finished_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (test_execution_id),
    KEY ix_execution_cycle_result (test_cycle_id, result),
    KEY ix_execution_case_time (test_case_id, created_at),
    CONSTRAINT fk_execution_cycle FOREIGN KEY (test_cycle_id) REFERENCES test_cycle(test_cycle_id),
    CONSTRAINT fk_execution_case FOREIGN KEY (test_case_id) REFERENCES test_case(test_case_id),
    CONSTRAINT fk_execution_assignee FOREIGN KEY (assigned_to) REFERENCES app_user(user_id),
    CONSTRAINT fk_execution_executor FOREIGN KEY (executed_by) REFERENCES app_user(user_id),
    CONSTRAINT chk_execution_result CHECK (result IN ('NOT_RUN', 'PASS', 'FAIL', 'BLOCKED')),
    CONSTRAINT chk_execution_case_version CHECK (test_case_version >= 1),
    CONSTRAINT chk_execution_time CHECK (finished_at IS NULL OR started_at IS NULL OR finished_at >= started_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE defect (
    defect_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    defect_key VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    defect_status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    reporter_id BIGINT NOT NULL,
    assignee_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at DATETIME NULL,
    PRIMARY KEY (defect_id),
    UNIQUE KEY uq_defect_project_key (project_id, defect_key),
    KEY ix_defect_project_status (project_id, defect_status),
    KEY ix_defect_project_severity (project_id, severity),
    CONSTRAINT fk_defect_project FOREIGN KEY (project_id) REFERENCES project(project_id),
    CONSTRAINT fk_defect_reporter FOREIGN KEY (reporter_id) REFERENCES app_user(user_id),
    CONSTRAINT fk_defect_assignee FOREIGN KEY (assignee_id) REFERENCES app_user(user_id),
    CONSTRAINT chk_defect_severity CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_defect_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_defect_status CHECK (defect_status IN ('NEW', 'TRIAGED', 'IN_PROGRESS', 'FIXED', 'READY_FOR_RETEST', 'CLOSED', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE execution_defect (
    test_execution_id BIGINT NOT NULL,
    defect_id BIGINT NOT NULL,
    PRIMARY KEY (test_execution_id, defect_id),
    CONSTRAINT fk_execution_defect_execution FOREIGN KEY (test_execution_id) REFERENCES test_execution(test_execution_id),
    CONSTRAINT fk_execution_defect_defect FOREIGN KEY (defect_id) REFERENCES defect(defect_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE audit_event (
    audit_event_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    actor_user_id BIGINT NOT NULL,
    entity_type VARCHAR(40) NOT NULL,
    entity_id BIGINT NOT NULL,
    action_code VARCHAR(60) NOT NULL,
    before_state JSON NULL,
    after_state JSON NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (audit_event_id),
    KEY ix_audit_project_time (project_id, created_at),
    KEY ix_audit_entity (entity_type, entity_id),
    CONSTRAINT fk_audit_project FOREIGN KEY (project_id) REFERENCES project(project_id),
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_user_id) REFERENCES app_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Seed role codes only after the project team approves the permission matrix.
-- Suggested codes: PLATFORM_ADMIN, PROJECT_MANAGER, QA_ENGINEER, DEVELOPER, VIEWER.
