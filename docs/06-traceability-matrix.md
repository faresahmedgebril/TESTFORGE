# Requirements Traceability Matrix

This is the initial forward/backward traceability baseline. Replace planned test IDs with actual Jira/test-case identifiers as the project is implemented.

| Requirement | Design component | Database objects | Verification evidence |
|---|---|---|---|
| FR-001 Authentication | Auth API + auth service + login view | app_user, user_role | UT-AUTH-01..; API-AUTH-01..; UAT-LOGIN-01 |
| FR-002 Server-side RBAC | Authorization policy in application layer | role, permission, role_permission, project_member | API-RBAC-01..; SEC-RBAC-01.. |
| FR-003 Project management | Project use cases and project screens | project | UT-PROJ-01..; IT-PROJ-01..; UAT-PM-01 |
| FR-004 Membership | Membership service and project member screen | project_member | API-MEMBER-01..; SEC-MEMBER-01.. |
| FR-005 Requirements | Requirement service and register | requirement | UT-REQ-01..; IT-REQ-01..; UAT-REQ-01 |
| FR-006 Design traceability | Trace service and graph adapter | design_artifact, requirement_design | UT-GRAPH-01..; IT-TRACE-01.. |
| FR-007 Test design | Test case service and editor | test_suite, test_case, test_step, requirement_test_case | UT-TC-01..; IT-TC-01..; UAT-QA-01 |
| FR-008 Test cycles | Cycle service and planner | test_cycle, test_execution | UT-CYCLE-01..; API-CYCLE-01.. |
| FR-009 Test execution | Execution service and execution screen | test_execution | UT-EXEC-01..; IT-EXEC-01..; UAT-EXEC-01 |
| FR-010 Defect creation | Defect service and create-defect workflow | defect, execution_defect | IT-DEFECT-01..; API-DEFECT-01.. |
| FR-011 Defect workflow | Defect assignment and state-transition service | defect, audit_event | UT-DEFECT-01..; UAT-DEV-01 |
| FR-012 Quality dashboard | Dashboard query service and PM/QA views | test_execution, defect, requirement_test_case | IT-DASH-01..; SYS-DASH-01.. |
| FR-013 Impact analysis | Traceability graph and impact query | requirement_design, requirement_test_case plus execution links | UT-IMPACT-01..; SYS-IMPACT-01.. |
| FR-014 Audit history | Audit writer and audit viewer | audit_event | IT-AUDIT-01..; API-AUDIT-01.. |
| FR-015 Search/filter | Search use cases and paginated views | indexed project/requirement/case/execution/defect fields | API-SEARCH-01..; PERF-SEARCH-01.. |
| FR-016 Historical execution | Versioned test case/execution workflow | test_case, test_execution | IT-HISTORY-01..; SYS-HISTORY-01.. |

## Traceability rules

1. No Must requirement is complete without at least one verification case.
2. Every test case should link to at least one requirement unless explicitly classified as a non-functional or exploratory test.
3. Every test execution must point to a test-case version.
4. Every defect created from a test failure must link to its source execution.
5. Changing a requirement triggers an impact review, not automatic mutation of old evidence.
6. Jira issue keys and actual test-case IDs should be added here after the Jira project is selected.