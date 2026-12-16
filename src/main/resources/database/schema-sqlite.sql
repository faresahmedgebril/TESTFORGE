CREATE TABLE IF NOT EXISTS users (
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL COLLATE NOCASE UNIQUE,
    password_hash TEXT NOT NULL,
    global_role TEXT NOT NULL DEFAULT 'USER'
        CHECK (global_role IN ('ADMIN', 'USER')),
    account_status TEXT NOT NULL DEFAULT 'ACTIVE'
        CHECK (account_status IN ('ACTIVE', 'DISABLED')),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS projects (
    project_id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_key TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL,
    description TEXT,
    project_status TEXT NOT NULL DEFAULT 'ACTIVE'
        CHECK (project_status IN ('ACTIVE', 'ON_HOLD', 'COMPLETED', 'ARCHIVED')),
    start_date TEXT,
    target_end_date TEXT,
    created_by INTEGER NOT NULL,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS project_members (
    project_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    project_role TEXT NOT NULL DEFAULT 'TESTER'
        CHECK (project_role IN ('PROJECT_MANAGER', 'TESTER', 'VIEWER')),
    joined_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id),
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS requirements (
    requirement_id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id INTEGER NOT NULL,
    requirement_key TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    priority TEXT NOT NULL DEFAULT 'MEDIUM'
        CHECK (priority IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    requirement_status TEXT NOT NULL DEFAULT 'DRAFT'
        CHECK (requirement_status IN ('DRAFT', 'APPROVED', 'IMPLEMENTED', 'VERIFIED', 'REJECTED')),
    created_by INTEGER NOT NULL,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (project_id, requirement_key),
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS test_suites (
    suite_id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id INTEGER NOT NULL,
    parent_suite_id INTEGER,
    name TEXT NOT NULL,
    description TEXT,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (project_id, name),
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (parent_suite_id) REFERENCES test_suites(suite_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS test_cases (
    test_case_id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id INTEGER NOT NULL,
    suite_id INTEGER,
    case_key TEXT NOT NULL,
    title TEXT NOT NULL,
    preconditions TEXT,
    expected_result TEXT NOT NULL,
    priority TEXT NOT NULL DEFAULT 'MEDIUM'
        CHECK (priority IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    case_status TEXT NOT NULL DEFAULT 'DRAFT'
        CHECK (case_status IN ('DRAFT', 'READY', 'DEPRECATED')),
    created_by INTEGER NOT NULL,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (project_id, case_key),
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (suite_id) REFERENCES test_suites(suite_id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS test_case_steps (
    step_id INTEGER PRIMARY KEY AUTOINCREMENT,
    test_case_id INTEGER NOT NULL,
    step_order INTEGER NOT NULL CHECK (step_order > 0),
    step_action TEXT NOT NULL,
    test_data TEXT,
    expected_step_result TEXT,
    UNIQUE (test_case_id, step_order),
    FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS requirement_test_cases (
    requirement_id INTEGER NOT NULL,
    test_case_id INTEGER NOT NULL,
    linked_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (requirement_id, test_case_id),
    FOREIGN KEY (requirement_id) REFERENCES requirements(requirement_id) ON DELETE CASCADE,
    FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS test_runs (
    test_run_id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id INTEGER NOT NULL,
    run_code TEXT NOT NULL,
    name TEXT NOT NULL,
    environment TEXT NOT NULL,
    build_version TEXT,
    run_status TEXT NOT NULL DEFAULT 'PLANNED'
        CHECK (run_status IN ('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    started_by INTEGER NOT NULL,
    planned_at TEXT,
    started_at TEXT,
    completed_at TEXT,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (project_id, run_code),
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (started_by) REFERENCES users(user_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS test_run_cases (
    run_case_id INTEGER PRIMARY KEY AUTOINCREMENT,
    test_run_id INTEGER NOT NULL,
    test_case_id INTEGER NOT NULL,
    assigned_to INTEGER,
    executed_by INTEGER,
    result TEXT NOT NULL DEFAULT 'NOT_RUN'
        CHECK (result IN ('NOT_RUN', 'PASS', 'FAIL', 'BLOCKED')),
    actual_result TEXT,
    execution_notes TEXT,
    executed_at TEXT,
    UNIQUE (test_run_id, test_case_id),
    FOREIGN KEY (test_run_id) REFERENCES test_runs(test_run_id) ON DELETE CASCADE,
    FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id) ON DELETE RESTRICT,
    FOREIGN KEY (assigned_to) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (executed_by) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS defects (
    defect_id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id INTEGER NOT NULL,
    defect_key TEXT NOT NULL,
    source_run_case_id INTEGER,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    steps_to_reproduce TEXT NOT NULL,
    expected_result TEXT,
    actual_result TEXT,
    severity TEXT NOT NULL DEFAULT 'MEDIUM'
        CHECK (severity IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    priority TEXT NOT NULL DEFAULT 'MEDIUM'
        CHECK (priority IN ('URGENT', 'HIGH', 'MEDIUM', 'LOW')),
    defect_status TEXT NOT NULL DEFAULT 'NEW'
        CHECK (defect_status IN ('NEW', 'CONFIRMED', 'IN_PROGRESS', 'FIXED', 'RETEST', 'CLOSED', 'REOPENED', 'REJECTED')),
    environment TEXT,
    reported_by INTEGER NOT NULL,
    assigned_to INTEGER,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (project_id, defect_key),
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (source_run_case_id) REFERENCES test_run_cases(run_case_id) ON DELETE SET NULL,
    FOREIGN KEY (reported_by) REFERENCES users(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (assigned_to) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS defect_comments (
    comment_id INTEGER PRIMARY KEY AUTOINCREMENT,
    defect_id INTEGER NOT NULL,
    author_id INTEGER NOT NULL,
    comment_text TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (defect_id) REFERENCES defects(defect_id) ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES users(user_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS audit_logs (
    audit_id INTEGER PRIMARY KEY AUTOINCREMENT,
    actor_id INTEGER,
    project_id INTEGER,
    entity_type TEXT NOT NULL,
    entity_id INTEGER NOT NULL,
    action TEXT NOT NULL,
    before_json TEXT,
    after_json TEXT,
    occurred_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (actor_id) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_projects_status ON projects(project_status, updated_at);
CREATE INDEX IF NOT EXISTS ix_project_members_user_role ON project_members(user_id, project_role);
CREATE INDEX IF NOT EXISTS ix_requirements_project_status ON requirements(project_id, requirement_status);
CREATE INDEX IF NOT EXISTS ix_test_cases_project_status ON test_cases(project_id, case_status, priority);
CREATE INDEX IF NOT EXISTS ix_rtc_test_case ON requirement_test_cases(test_case_id, requirement_id);
CREATE INDEX IF NOT EXISTS ix_test_runs_project_status ON test_runs(project_id, run_status);
CREATE INDEX IF NOT EXISTS ix_run_cases_result ON test_run_cases(test_run_id, result);
CREATE INDEX IF NOT EXISTS ix_defects_project_status_severity ON defects(project_id, defect_status, severity);
CREATE INDEX IF NOT EXISTS ix_defect_comments_history ON defect_comments(defect_id, created_at);
CREATE INDEX IF NOT EXISTS ix_audit_project_time ON audit_logs(project_id, occurred_at);
CREATE INDEX IF NOT EXISTS ix_audit_entity ON audit_logs(entity_type, entity_id, occurred_at);

CREATE VIEW IF NOT EXISTS vw_project_execution_summary AS
SELECT
    p.project_id,
    p.project_key,
    p.name AS project_name,
    COUNT(rc.run_case_id) AS total_run_cases,
    COALESCE(SUM(CASE WHEN rc.result = 'PASS' THEN 1 ELSE 0 END), 0) AS passed,
    COALESCE(SUM(CASE WHEN rc.result = 'FAIL' THEN 1 ELSE 0 END), 0) AS failed,
    COALESCE(SUM(CASE WHEN rc.result = 'BLOCKED' THEN 1 ELSE 0 END), 0) AS blocked,
    COALESCE(SUM(CASE WHEN rc.result = 'NOT_RUN' THEN 1 ELSE 0 END), 0) AS not_run,
    CASE
        WHEN COUNT(CASE WHEN rc.result IN ('PASS', 'FAIL', 'BLOCKED') THEN 1 END) = 0
        THEN 0
        ELSE ROUND(
            100.0 * SUM(CASE WHEN rc.result = 'PASS' THEN 1 ELSE 0 END)
            / COUNT(CASE WHEN rc.result IN ('PASS', 'FAIL', 'BLOCKED') THEN 1 END),
            2
        )
    END AS pass_rate
FROM projects p
LEFT JOIN test_runs r ON r.project_id = p.project_id
LEFT JOIN test_run_cases rc ON rc.test_run_id = r.test_run_id
GROUP BY p.project_id, p.project_key, p.name;

CREATE VIEW IF NOT EXISTS vw_open_defects_by_severity AS
SELECT project_id, severity, COUNT(*) AS open_count
FROM defects
WHERE defect_status NOT IN ('CLOSED', 'REJECTED')
GROUP BY project_id, severity;
