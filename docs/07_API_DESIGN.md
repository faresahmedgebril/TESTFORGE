# TestForge — REST API Design

**Base path:** /api/v1  
**Transport:** HTTPS + JSON  
**Backend:** Spring Boot  
**Client:** JavaFX desktop application

## 1. API conventions

- Use plural resource names and stable identifiers.
- Return DTOs, never persistence entities.
- Use standard HTTP methods and status codes.
- Scope every project resource by project key/ID and verify membership in the service layer.
- Validate all request DTOs on the server.
- Use pagination for list endpoints: page, size, sort.
- Use UTC ISO-8601 timestamps.
- Keep business rules in services, not controllers.
- Return a correlation/request ID for support and logs.
- Do not include stack traces, SQL, password hashes, tokens or internal exception details in responses.

## 2. Endpoint map

| Method | Endpoint | Roles | Purpose |
|---|---|---|---|
| POST | /auth/login | Public | Authenticate and issue access token |
| POST | /auth/refresh | Authenticated refresh credential | Rotate/refresh token |
| POST | /auth/logout | Authenticated | Revoke refresh session |
| GET | /users/me | Any authenticated | Current profile and permissions |
| GET/POST | /users | Admin | List/create users |
| GET/PATCH | /users/{userId} | Admin | Read/update/deactivate user |
| PUT | /users/{userId}/roles | Admin | Replace role assignments |
| GET/POST | /projects | Admin, Manager | List/create projects |
| GET/PATCH | /projects/{projectId} | Project member; Manager for edits | Read/update project |
| GET/POST | /projects/{projectId}/members | Manager, Admin | List/add members |
| DELETE | /projects/{projectId}/members/{userId} | Manager, Admin | Remove member access |
| GET/POST | /projects/{projectId}/requirements | QA, Manager | List/create requirements |
| GET/PATCH | /requirements/{requirementId} | Project member; QA for edits | Read/update requirement |
| GET/POST | /projects/{projectId}/suites | QA, Manager | List/create suites |
| GET/POST | /suites/{suiteId}/cases | QA | List/create test cases |
| GET/PATCH | /cases/{caseId} | Project member; QA for edits | Read/update test case |
| PUT | /cases/{caseId}/steps | QA | Replace ordered step list atomically |
| PUT | /requirements/{requirementId}/test-cases | QA | Update traceability links |
| GET/POST | /projects/{projectId}/runs | QA, Manager | List/create test runs |
| GET | /runs/{runId} | Project member | Run details and progress |
| POST | /runs/{runId}/executions | QA | Record execution attempt |
| GET | /runs/{runId}/executions | QA, Manager | List execution history |
| GET/POST | /projects/{projectId}/defects | QA, Manager | List/report defects |
| GET/PATCH | /defects/{defectId} | Project member; Developer/QA for allowed transitions | Read/update defect |
| POST | /defects/{defectId}/comments | Project member | Add defect comment |
| POST | /defects/{defectId}/executions | QA | Link additional execution evidence |
| GET | /projects/{projectId}/reports/overview | Manager, QA | Summary metrics |
| GET | /projects/{projectId}/reports/traceability | Manager, QA | Requirements and linked tests |
| GET | /projects/{projectId}/audit | Admin, Manager | Audit history |

## 3. Example request/response contracts

### Create a requirement

Request:
    POST /api/v1/projects/{projectId}/requirements
    {
      "title": "Login rejects invalid credentials",
      "description": "The application must reject incorrect credentials...",
      "priority": "HIGH"
    }

Response: 201 Created with requirementId, requirementKey, projectId, title, status, createdAt.

### Create a test execution attempt

Request:
    POST /api/v1/runs/{runId}/executions
    {
      "testCaseId": 210,
      "result": "FAIL",
      "actualResult": "The application accepted an invalid password.",
      "notes": "Observed on the test environment."
    }

Response: 201 Created with executionId, attemptNo, result, executedBy, startedAt/finishedAt.

A test run snapshots its selected cases in `test_run_cases`; each starts with current_status `NOT_RUN`. An actual execution creates an append-only `test_executions` row (PASS, FAIL, BLOCKED) and updates the run-case display status in the same transaction. A retest creates a new attempt number. The previous attempt is immutable.

### Report a defect from an execution

Request:
    POST /api/v1/projects/{projectId}/defects
    {
      "title": "Invalid password is accepted",
      "description": "Login succeeds with an incorrect password.",
      "stepsToReproduce": "1. Open login. 2. Enter a valid email. 3. Enter an incorrect password. 4. Submit.",
      "expectedResult": "Login is rejected with a generic authentication error.",
      "actualResult": "The user is authenticated.",
      "severity": "CRITICAL",
      "priority": "HIGH",
      "executionIds": [9001]
    }

The service validates that all linked executions belong to the same project before saving the defect and its evidence links in one transaction.

## 4. Standard error contract

    {
      "timestamp": "2026-12-03T12:00:00Z",
      "status": 400,
      "code": "VALIDATION_ERROR",
      "message": "One or more fields are invalid.",
      "fieldErrors": [
        {
          "field": "title",
          "message": "Title is required."
        }
      ],
      "requestId": "correlation-id"
    }

Use 400 for invalid input, 401 for unauthenticated requests, 403 for forbidden actions, 404 for missing resources, 409 for conflicts (duplicate key or illegal state transition), and 500 for unexpected server errors.

## 5. Domain state rules

- Test run: PLANNED → IN_PROGRESS → COMPLETED; cancellation is allowed only before completion.
- Run-case display state: NOT_RUN, PASS, FAIL, BLOCKED. Actual execution attempts store PASS, FAIL, or BLOCKED and are append-only after submission.
- Defect: NEW → TRIAGED → ASSIGNED → IN_PROGRESS → FIXED → READY_FOR_RETEST → VERIFIED → CLOSED.
- Defect alternate states: REOPENED, REJECTED, DUPLICATE, DEFERRED.
- A developer cannot set VERIFIED or CLOSED.
- A QA Engineer cannot change project membership or global user roles.
- A manager cannot rewrite the actual result of a submitted execution.

Validate transitions in one domain service method; do not allow arbitrary status strings from the client.

## 6. Security and operational requirements

- Keep access tokens short-lived; rotate refresh credentials and store only a secure hash of refresh tokens.
- Passwords are stored as strong one-way hashes (BCrypt or Argon2).
- Never return authorization secrets in user DTOs.
- Use server-side project membership checks for every project-scoped endpoint.
- Apply request-size limits and file-upload MIME/size checks.
- Apply rate limits to authentication attempts.
- Log request ID, actor ID, action and outcome; redact secrets and personal data where not needed.
- Make state-changing APIs transactional and idempotent where retry semantics require it.
