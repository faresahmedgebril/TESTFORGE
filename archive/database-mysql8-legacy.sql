-- TESTFORGE MySQL 8.x schema. Canonical database name: testforge.
-- Run once: mysql -u root -p < database/schema.sql
-- First ADMIN is created by the application bootstrap; no plain-text passwords are seeded.

CREATE DATABASE IF NOT EXISTS testforge CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE testforge;

CREATE TABLE IF NOT EXISTS users (
 user_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 full_name VARCHAR(120) NOT NULL,
 email VARCHAR(190) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 global_role ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER',
 account_status ENUM('ACTIVE','DISABLED') NOT NULL DEFAULT 'ACTIVE',
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS projects (
 project_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 project_key VARCHAR(20) NOT NULL UNIQUE,
 name VARCHAR(160) NOT NULL,
 description TEXT NULL,
 project_status ENUM('ACTIVE','ON_HOLD','COMPLETED','ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
 start_date DATE NULL,
 target_end_date DATE NULL,
 created_by BIGINT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_projects_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
 INDEX ix_projects_status (project_status,updated_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS project_members (
 project_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 project_role ENUM('PROJECT_MANAGER','TESTER','VIEWER') NOT NULL DEFAULT 'TESTER',
 joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 PRIMARY KEY (project_id,user_id),
 CONSTRAINT fk_project_members_project FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
 CONSTRAINT fk_project_members_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
 INDEX ix_project_members_user_role (user_id,project_role)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS requirements (
 requirement_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 project_id BIGINT NOT NULL,
 requirement_key VARCHAR(30) NOT NULL,
 title VARCHAR(180) NOT NULL,
 description TEXT NOT NULL,
 priority ENUM('CRITICAL','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
 requirement_status ENUM('DRAFT','APPROVED','IMPLEMENTED','VERIFIED','REJECTED') NOT NULL DEFAULT 'DRAFT',
 created_by BIGINT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT uq_requirement_project_key UNIQUE (project_id,requirement_key),
 CONSTRAINT fk_requirements_project FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
 CONSTRAINT fk_requirements_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
 INDEX ix_requirements_project_status (project_id,requirement_status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_suites (
 suite_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 project_id BIGINT NOT NULL,
 parent_suite_id BIGINT NULL,
 name VARCHAR(140) NOT NULL,
 description TEXT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uq_suite_project_name UNIQUE (project_id,name),
 CONSTRAINT fk_test_suites_project FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
 CONSTRAINT fk_test_suites_parent FOREIGN KEY (parent_suite_id) REFERENCES test_suites(suite_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_cases (
 test_case_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 project_id BIGINT NOT NULL,
 suite_id BIGINT NULL,
 case_key VARCHAR(30) NOT NULL,
 title VARCHAR(180) NOT NULL,
 preconditions TEXT NULL,
 expected_result TEXT NOT NULL,
 priority ENUM('CRITICAL','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
 case_status ENUM('DRAFT','READY','DEPRECATED') NOT NULL DEFAULT 'DRAFT',
 created_by BIGINT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT uq_case_project_key UNIQUE (project_id,case_key),
 CONSTRAINT fk_test_cases_project FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
 CONSTRAINT fk_test_cases_suite FOREIGN KEY (suite_id) REFERENCES test_suites(suite_id) ON DELETE SET NULL,
 CONSTRAINT fk_test_cases_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
 INDEX ix_test_cases_project_status (project_id,case_status,priority)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_case_steps (
 step_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 test_case_id BIGINT NOT NULL,
 step_order INT NOT NULL,
 step_action TEXT NOT NULL,
 test_data TEXT NULL,
 expected_step_result TEXT NULL,
 CONSTRAINT uq_test_case_step_order UNIQUE (test_case_id,step_order),
 CONSTRAINT ck_step_order_positive CHECK (step_order > 0),
 CONSTRAINT fk_test_case_steps_case FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS requirement_test_cases (
 requirement_id BIGINT NOT NULL,
 test_case_id BIGINT NOT NULL,
 linked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 PRIMARY KEY (requirement_id,test_case_id),
 CONSTRAINT fk_rtc_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(requirement_id) ON DELETE CASCADE,
 CONSTRAINT fk_rtc_case FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id) ON DELETE CASCADE,
 INDEX ix_rtc_test_case (test_case_id,requirement_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_runs (
 test_run_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 project_id BIGINT NOT NULL,
 run_code VARCHAR(30) NOT NULL,
 name VARCHAR(160) NOT NULL,
 environment VARCHAR(80) NOT NULL,
 build_version VARCHAR(80) NULL,
 run_status ENUM('PLANNED','IN_PROGRESS','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
 started_by BIGINT NOT NULL,
 planned_at TIMESTAMP NULL,
 started_at TIMESTAMP NULL,
 completed_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uq_run_project_code UNIQUE (project_id,run_code),
 CONSTRAINT fk_test_runs_project FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
 CONSTRAINT fk_test_runs_starter FOREIGN KEY (started_by) REFERENCES users(user_id),
 INDEX ix_test_runs_project_status (project_id,run_status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_run_cases (
 run_case_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 test_run_id BIGINT NOT NULL,
 test_case_id BIGINT NOT NULL,
 assigned_to BIGINT NULL,
 executed_by BIGINT NULL,
 result ENUM('NOT_RUN','PASS','FAIL','BLOCKED') NOT NULL DEFAULT 'NOT_RUN',
 actual_result TEXT NULL,
 execution_notes TEXT NULL,
 executed_at TIMESTAMP NULL,
 CONSTRAINT uq_run_case UNIQUE (test_run_id,test_case_id),
 CONSTRAINT fk_run_cases_run FOREIGN KEY (test_run_id) REFERENCES test_runs(test_run_id) ON DELETE CASCADE,
 CONSTRAINT fk_run_cases_case FOREIGN KEY (test_case_id) REFERENCES test_cases(test_case_id),
 CONSTRAINT fk_run_cases_assignee FOREIGN KEY (assigned_to) REFERENCES users(user_id) ON DELETE SET NULL,
 CONSTRAINT fk_run_cases_executor FOREIGN KEY (executed_by) REFERENCES users(user_id) ON DELETE SET NULL,
 INDEX ix_run_cases_result (test_run_id,result)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS defects (
 defect_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 project_id BIGINT NOT NULL,
 defect_key VARCHAR(30) NOT NULL,
 source_run_case_id BIGINT NULL,
 title VARCHAR(180) NOT NULL,
 description TEXT NOT NULL,
 steps_to_reproduce TEXT NOT NULL,
 expected_result TEXT NULL,
 actual_result TEXT NULL,
 severity ENUM('CRITICAL','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
 priority ENUM('URGENT','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
 defect_status ENUM('NEW','CONFIRMED','IN_PROGRESS','FIXED','RETEST','CLOSED','REOPENED','REJECTED') NOT NULL DEFAULT 'NEW',
 environment VARCHAR(80) NULL,
 reported_by BIGINT NOT NULL,
 assigned_to BIGINT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT uq_defect_project_key UNIQUE (project_id,defect_key),
 CONSTRAINT fk_defects_project FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
 CONSTRAINT fk_defects_source_run_case FOREIGN KEY (source_run_case_id) REFERENCES test_run_cases(run_case_id) ON DELETE SET NULL,
 CONSTRAINT fk_defects_reporter FOREIGN KEY (reported_by) REFERENCES users(user_id),
 CONSTRAINT fk_defects_assignee FOREIGN KEY (assigned_to) REFERENCES users(user_id) ON DELETE SET NULL,
 INDEX ix_defects_project_status_severity (project_id,defect_status,severity)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS defect_comments (
 comment_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 defect_id BIGINT NOT NULL,
 author_id BIGINT NOT NULL,
 comment_text TEXT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_defect_comments_defect FOREIGN KEY (defect_id) REFERENCES defects(defect_id) ON DELETE CASCADE,
 CONSTRAINT fk_defect_comments_author FOREIGN KEY (author_id) REFERENCES users(user_id),
 INDEX ix_defect_comments_history (defect_id,created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS audit_logs (
 audit_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 actor_id BIGINT NULL,
 project_id BIGINT NULL,
 entity_type VARCHAR(60) NOT NULL,
 entity_id BIGINT NOT NULL,
 action VARCHAR(60) NOT NULL,
 before_json JSON NULL,
 after_json JSON NULL,
 occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_audit_logs_actor FOREIGN KEY (actor_id) REFERENCES users(user_id) ON DELETE SET NULL,
 CONSTRAINT fk_audit_logs_project FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE SET NULL,
 INDEX ix_audit_project_time (project_id,occurred_at),
 INDEX ix_audit_entity (entity_type,entity_id,occurred_at)
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW vw_project_execution_summary AS
SELECT p.project_id,p.project_key,p.name AS project_name,
       COUNT(c.run_case_id) AS total_run_cases,
       COALESCE(SUM(c.result='PASS'),0) AS passed,
       COALESCE(SUM(c.result='FAIL'),0) AS failed,
       COALESCE(SUM(c.result='BLOCKED'),0) AS blocked,
       COALESCE(SUM(c.result='NOT_RUN'),0) AS not_run,
       CASE WHEN SUM(c.result IN ('PASS','FAIL','BLOCKED'))=0 THEN 0
            ELSE ROUND(100.0*SUM(c.result='PASS')/SUM(c.result IN ('PASS','FAIL','BLOCKED')),2) END AS pass_rate
FROM projects p
LEFT JOIN test_runs r ON r.project_id=p.project_id
LEFT JOIN test_run_cases c ON c.test_run_id=r.test_run_id
GROUP BY p.project_id,p.project_key,p.name;

CREATE OR REPLACE VIEW vw_open_defects_by_severity AS
SELECT project_id,severity,COUNT(*) AS open_count
FROM defects WHERE defect_status NOT IN ('CLOSED','REJECTED')
GROUP BY project_id,severity;

DROP PROCEDURE IF EXISTS sp_project_execution_summary;
DELIMITER $$
CREATE PROCEDURE sp_project_execution_summary(IN p_project_id BIGINT)
BEGIN
  SELECT project_id,project_key,project_name,total_run_cases,passed,failed,blocked,not_run,pass_rate
  FROM vw_project_execution_summary WHERE project_id=p_project_id;
END$$
DELIMITER ;
