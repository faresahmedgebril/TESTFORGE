# TestForge — Initial Test Case Catalogue

**Version:** 0.1  
**Execution status:** Pending — these are designed test cases, not executed test results.  
**Method:** V-Model traceability. Each test case must link to one or more requirements and a design artifact.

| Test Case ID | Requirement | Test level | Scenario | Expected result |
|---|---|---|---|---|
| TC-AUTH-001 | FR-001 | System | Login with valid active-user credentials | User is authenticated and routed to authorized workspace |
| TC-AUTH-002 | FR-001 | System | Login with incorrect password | Login is rejected with a generic error; no field-specific disclosure |
| TC-AUTH-003 | FR-001 | Integration | Login using deactivated account | Authentication is rejected; no session is issued |
| TC-AUTH-004 | FR-001 | Integration | Refresh or reuse a revoked/expired session | Request is rejected and no new access is issued |
| TC-SEC-001 | FR-002 | Integration | QA user attempts administrator-only role change | API returns 403; no role data changes |
| TC-SEC-002 | NFR-002 | Integration | Register/create a user and inspect persisted credential | Stored credential is a strong one-way hash, not plaintext |
| TC-PROJ-001 | FR-004 | System | User from Project A requests Project B resource without membership | API returns 403/404 according to disclosure policy; no Project B data is returned |
| TC-PROJ-002 | FR-004 | Integration | Create project with a duplicate project key | API returns conflict; existing project remains unchanged |
| TC-REQ-001 | FR-005 | System | QA creates a valid requirement | Requirement is saved with a stable project-scoped key |
| TC-REQ-002 | FR-005 | Integration | Create requirement with blank title or description | Server validation rejects it and returns field-level errors |
| TC-REQ-003 | FR-005 | Integration | Create duplicate requirement key in the same project | Database unique constraint prevents duplicate record |
| TC-TRACE-001 | FR-007 | Unit / Integration | Link one requirement to several active test cases | Traceability displays all linked cases without duplicate links |
| TC-TRACE-002 | FR-007 | System | Open a requirement with no active linked test cases | Requirement is identified as uncovered |
| TC-CASE-001 | FR-006 | System | Create a test case with multiple ordered steps | Steps persist and display in ascending step_order |
| TC-CASE-002 | FR-006 | Integration | Save duplicate step_order values within one test case | Operation is rejected; existing step order remains intact |
| TC-CASE-003 | FR-006 | Integration | Add a test case using a duplicate case key in the same suite | API returns conflict |
| TC-RUN-001 | FR-008 | System | Create a run with build and environment metadata | Run is created with immutable initial metadata and selected-case snapshot |
| TC-RUN-002 | FR-008 | Unit | Prepare a run using duplicate test case IDs | Run preparation rejects duplicate IDs before persistence |
| TC-RUN-003 | FR-008 | Integration | Add a test case from a different project to a run | Service rejects the cross-project association |
| TC-EXEC-001 | FR-009 | System | Execute a selected case and mark Pass | New attempt is stored with executor, timestamps and actual result |
| TC-EXEC-002 | FR-009 | System | Execute a case and mark Fail with observed mismatch | Failed attempt is stored; actual result is required |
| TC-EXEC-003 | FR-009 | System | Retest a failed case after a fix | A new attempt is appended; previous attempt remains unchanged |
| TC-EXEC-004 | FR-009 | System | View selected case before any attempt exists | Current run-case status is Not Run |
| TC-DEF-001 | FR-010 | Integration | Report a defect from a failed execution | Defect and execution link are created in one transaction |
| TC-DEF-002 | FR-010 | Integration | Submit defect without reproduction steps or expected/actual results | Validation rejects incomplete defect report |
| TC-DEF-003 | FR-011 | System | Developer attempts to mark a defect Verified or Closed | Transition is rejected; QA evidence is required |
| TC-DEF-004 | FR-011 | System | QA retest fails after developer marks defect Fixed | Defect becomes Reopened; old and new attempts remain available |
| TC-DASH-001 | FR-012 | Integration | Generate execution summary containing passed, failed, blocked and not-run cases | Counts reconcile with run-case states; Not Run is not counted as a failed attempt |
| TC-DASH-002 | FR-012 | Unit / Integration | Compare requirement coverage with execution pass rate | Both metrics are calculated separately and can differ |
| TC-DB-001 | NFR-001 | Database | Apply migrations to an empty MySQL database | All tables, indexes and reference roles are created successfully |
| TC-DB-002 | NFR-001 | Database | Insert a child row referring to a nonexistent parent | Foreign-key constraint rejects the row |
| TC-DB-003 | NFR-001 | Database | Insert duplicate project-scoped requirement key | Unique constraint rejects the duplicate |
| TC-DB-004 | NFR-005 | Integration | Force failure while saving defect and execution links | Transaction rolls back; no partial defect/link remains |
| TC-PERF-001 | NFR-003 | Performance | Load a paginated run/defect list using a documented dataset | Measured response time, row count and query plan are recorded |
| TC-UI-001 | NFR-006 | System / Usability | Submit invalid form and navigate with keyboard | Errors are understandable; focus order is usable; no data is silently lost |

## Traceability rules

- A requirement with no test case is uncovered; a linked test case is not proof of passing behaviour.
- A test execution with result Fail should normally link to a defect.
- Retesting appends a new execution attempt.
- All test data must be synthetic; never store real account passwords or production records.
- Record actual results, execution environment, build, evidence and related defect key when execution begins.
