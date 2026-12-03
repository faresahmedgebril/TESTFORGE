# TestForge — JavaFX UI / UX Design Specification

**Target:** Desktop application  
**Visual direction:** professional QA workspace; information-dense but calm, consistent, accessible.  
**Implementation:** JavaFX controls and CSS only.

## 1. Global application shell

Use a persistent three-part shell:
1. Left navigation rail with product logo, workspace/project switcher, role-aware navigation and collapse option.
2. Top bar with page title/breadcrumb, current project, global search, notification placeholder (deferred), and signed-in user menu.
3. Main content region with page actions, filters, tables/cards, and a consistent loading/empty/error state.

The initial layout should be designed for 1366×768 and remain usable at 1024×768. Do not depend on fixed absolute positions. Use JavaFX BorderPane, VBox, HBox, GridPane, SplitPane and TableView appropriately.

## 2. Navigation by role

| Section | Admin | Manager | QA Engineer | Developer |
|---|---:|---:|---:|---:|
| Overview | Yes | Yes | Yes | Yes |
| Projects / Members | Yes | Yes | Project access | Project access |
| Requirements | Yes | Review | Create/edit | Read |
| Test Suites / Cases | Yes | Review | Create/edit | Read |
| Test Runs / Execution | Yes | Read | Execute | Read |
| Defects | Yes | Review | Report/retest | Assigned defects |
| Reports / Traceability | Yes | Yes | Project metrics | Defect metrics |
| User / Role Administration | Yes | No | No | No |
| Audit History | Yes | Project activity | Own/project events | Own/project events |

Navigation visibility improves usability only. The API must enforce all permissions independently.

## 3. Screen inventory

### A. Sign In
- Centered sign-in panel with TestForge wordmark.
- Email and password fields, show/hide password control, sign-in action.
- Inline validation and a generic authentication failure message.
- Loading state disables repeat submission.
- No public registration in MVP; account creation is administrator-controlled.

### B. Overview Dashboard
- Header: greeting, selected project, date range.
- Four summary cards: total test cases, latest execution pass rate, open defects, uncovered requirements.
- Execution outcome distribution; do not combine Not Run with Failed.
- Recent test runs table.
- High-severity defects list.
- Traceability warning for requirements without active test cases.
- Empty state should guide the user to create/select a project, not show fake metrics.

### C. Project Workspace
- Project title, key, status, description and member list.
- Tabs: Overview, Requirements, Test Assets, Test Runs, Defects, Reports, Activity.
- Project membership and permissions visible to Manager/Admin.
- Project switcher must scope every page and query to the selected project.

### D. Requirements
- Table columns: Requirement ID, title, priority, status, linked test cases, updated date.
- Search and filters by status/priority.
- Create/edit form with title, description, priority and status.
- Details panel includes linked test cases and coverage status.
- Warn before deactivating/removing a requirement with linked evidence.

### E. Test Suites and Test Cases
- Left panel: suite tree/list.
- Main panel: case table with ID, title, type, priority, status, mapped requirements.
- Test case editor: preconditions, test data, type, priority and active state.
- Ordered step editor supports add, edit, remove and reorder.
- Each step has Action, Test Data and Expected Result.
- Show empty and validation states; prevent duplicate step order and case IDs.

### F. Test Run Setup
- Select project suite/cases, build version and environment.
- Show selected-case count and excluded/inactive cases.
- Review screen before creating the run.
- Once started, keep immutable run metadata; do not silently replace its original case set.

### G. Execution Workspace
- Run header: run name, environment, build, progress and status.
- Main work area: case description, preconditions, step list and expected results.
- Tester records actual result and selects Pass/Fail/Blocked.
- Failed execution offers “Report defect” with the current execution linked automatically.
- Retest creates a new attempt; prior attempt history remains visible.

### H. Defect Details
- Summary, defect ID, status, severity, priority, assignee and timestamps.
- Sections: Description, Steps to Reproduce, Expected Result, Actual Result, Environment, Evidence, Linked Executions, Comments, History.
- Developer actions: assign/accept, move to In Progress, mark Fixed, add comment.
- QA actions: Ready for Retest, Verify, Reopen, Close after verification.
- Make status and severity labels readable without relying on color.

### I. Reports and Traceability
- Separate metrics: requirement coverage, test execution coverage, pass rate, defect density/severity.
- Drill-down from each metric to the records that make up the count.
- Show “No data” rather than zero when no run has occurred.
- Export can be deferred; if implemented later, export only the selected project scope.

### J. Administration
- User list, active/deactivated state, role assignments and project access.
- Confirm deactivation and show the effect on active sessions.
- Never expose stored password hashes or access tokens.

## 4. Visual tokens

Use a small JavaFX CSS token set:
- Primary surface: near-white / light neutral.
- Main text: dark slate; secondary text: medium grey.
- Primary action: deep blue.
- Success: muted green; warning: amber; critical: red.
- Border: light grey; card radius: 8–10 px.
- Spacing scale: 4, 8, 12, 16, 24, 32 px.
- Typography: one readable sans-serif family, with distinct title/body/caption sizes.

Avoid gradients, excessive shadows, neon colors and multiple competing accent colors. A dark theme can be deferred until the main theme is approved.

## 5. Interaction standards

- Every destructive action has a confirmation step.
- Forms show field-level errors and retain valid entered values after a server validation error.
- Tables support loading, empty, error and populated states.
- Use pagination for large datasets; do not load an entire project into a TableView.
- Disable duplicate submissions while a request is in progress.
- Use confirmation messages for saved changes and non-blocking notifications for background results.
- Use keyboard focus indicators and logical tab order.
- Provide accessible labels for icons and status indicators.
- Date/time values are stored in UTC and formatted consistently in the UI.

## 6. Screen acceptance checklist

- The user sees only sections relevant to their assigned roles.
- Switching projects changes the data scope and breadcrumb.
- Tables paginate and retain filters during detail navigation where practical.
- Failed and Blocked executions are visually distinguishable.
- Defect status changes are shown with a history entry.
- The UI never reports success before the API confirms the operation.
- The UI handles network unavailable, unauthorized, validation, not-found and server-error responses.
