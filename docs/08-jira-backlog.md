# Proposed Jira Backlog — TESTFORGE

No TESTFORGE Jira project exists in the connected Jira site at the time this baseline was prepared. The available projects are KAN (cyberjocx), DC (DEMO CART), and SAM1 (example project). Do not place these tickets in KAN or DC without an explicit project decision. The issue set below is ready to create when a dedicated Jira project is available.

## Proposed project

- Project name: TESTFORGE
- Suggested project key: TF
- Process: V-Model delivery with a Scrum board for planning and review
- Labels: requirements, architecture, database, data-structures, backend, java-ui, qa, v-model, documentation

## Epic 1 — Requirements and Architecture Baseline

1. Baseline project scope and stakeholder requirements
   - Acceptance: FR/NFR list is reviewed; MVP and out-of-scope are agreed.
2. Create use cases and acceptance criteria
   - Acceptance: PM, QA, and Developer workflows have main and alternate flows.
3. Define Java module architecture and API contracts
   - Acceptance: module dependency rules and endpoint conventions are documented.
4. Reconcile existing documentation archive with proposed architecture
   - Acceptance: existing handbook, ERD, SQL, and diagrams are reviewed; differences and migration decisions are recorded.

## Epic 2 — Database and Persistence

5. Finalize relational ERD and normalization
   - Acceptance: entities, primary/foreign keys, cardinalities, and unique scopes are approved.
6. Implement reviewed MySQL migration baseline
   - Acceptance: schema builds on a clean database; constraints and indexes are verified.
7. Implement JDBC repositories and transaction boundaries
   - Acceptance: repository integration tests cover reads, writes, uniqueness, rollback, and foreign keys.
8. Implement data-integrity and query-performance tests
   - Acceptance: invalid cross-project links are rejected; paginated queries use appropriate indexes.

## Epic 3 — Data Structures and Traceability

9. Implement generic hash table and tests
   - Acceptance: collisions, resizing, removal, and lookup are tested.
10. Implement directed traceability graph
    - Acceptance: BFS/DFS, duplicate-edge handling, and impact traversal are tested.
11. Implement binary heap risk-based test queue
    - Acceptance: heap invariant, priority updates, and deterministic tie-breaking are tested.
12. Implement stack and linked-list utilities where used by the UI
    - Acceptance: editor undo/redo does not alter persisted test evidence.

## Epic 4 — Test Management Workflows

13. Implement authentication and project-scoped authorization
    - Acceptance: API tests prove allowed and forbidden actions for each role.
14. Implement project and requirement management
    - Acceptance: project keys and requirement keys are unique and requirements can be versioned.
15. Implement design artifact and traceability management
    - Acceptance: cross-project links are rejected and impact analysis is visible.
16. Implement test suite, test case, and step management
    - Acceptance: ordered test steps and requirement coverage persist correctly.
17. Implement test cycle and execution workflow
    - Acceptance: Pass, Fail, Blocked, and Not Run states work; actual result and case version are retained.
18. Implement defect reporting and developer workflow
    - Acceptance: defect can be created from Fail execution and retains its source link.
19. Implement project quality dashboard and audit history
    - Acceptance: dashboard totals reconcile with underlying execution and defect records.

## Epic 5 — V-Model Verification and Release

20. Define unit and data-structure verification suite
    - Acceptance: core invariants and business rules are covered by automated tests.
21. Define database and service integration suite
    - Acceptance: repository and transaction workflows pass against a disposable MySQL instance.
22. Verify API security and role boundaries
    - Acceptance: authentication, authorization, input validation, and error handling pass.
23. Execute desktop system and acceptance tests
    - Acceptance: PM, QA, and Developer end-to-end workflows pass with evidence.
24. Complete performance, usability, and release review
    - Acceptance: exit criteria are met and remaining issues have approved disposition.

## Jira implementation note

Create Epic issues first, then link child Stories/Tasks using the project's supported parent/Epic relationship. Add blockers/dependencies only after the relevant issue keys exist. Do not assume the Jira project key or issue types until the dedicated project is created and its metadata is read.