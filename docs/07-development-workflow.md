# 07 — Development and Code Collaboration Workflow

## Branch model
- `main`: integration baseline; it should always build.
- `feature/TFG-<issue>-short-name`: focused implementation branch.
- `bugfix/TFG-<issue>-short-name`: defect-fix branch.
- `implementation/*`: temporary integration branches for large MVP delivery and review.
- `docs/*`: documentation-only changes.

## Example
```bash
git switch -c feature/TFG-11-doubly-linked-list
git add .
git commit -m "TFG-11: implement generic doubly linked list"
git push -u origin feature/TFG-11-doubly-linked-list
```

## Pull request checklist
- Link the Jira issue.
- Explain affected screen, service, DAO and schema areas.
- Include test evidence and limitations.
- Update architecture, database docs or RTM when behavior changes.
- Do not commit secrets, database dumps, local configuration or unrelated formatting.
- Pass `mvn clean verify`.
- Request teammate review before merge.

## Definition of Done
1. Acceptance criteria are met.
2. Layer boundaries are respected.
3. JUnit and relevant SQLite persistence integration checks pass.
4. Required reviews are approved.
5. Documentation and traceability are updated.
6. Jira issue links to the merged PR and evidence.
7. No known Critical regression is introduced.

## Coding conventions
Use descriptive names, small methods, enums for fixed workflow values, prepared statements for dynamic SQL, try-with-resources for JDBC, and no silently swallowed exceptions. Keep SQL in DAO/schema files and permissions in services.

## Integration rhythm
Agree model fields, enum values, SQLite column names and DAO method signatures before parallel implementation. Integrate small changes continuously and run the complete Maven test suite before merging.
