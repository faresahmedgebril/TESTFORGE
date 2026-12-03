# 07 — Development and Code Collaboration Workflow

## 1. Branch model

- `main`: protected integration branch; should always build.
- `design/*`: architecture and product design work.
- `feature/TFG-<issue>-short-name`: one focused feature branch per Jira task.
- `bugfix/TFG-<issue>-short-name`: defect correction branch.

Do not commit feature work directly to `main`.

## 2. Branch and commit example

```bash
git switch -c feature/TFG-11-doubly-linked-list
git add .
git commit -m "TFG-11: implement generic doubly linked list"
git push -u origin feature/TFG-11-doubly-linked-list
```

## 3. Pull request checklist

Every PR must:
- Link its Jira issue (e.g. `TFG-11`).
- Explain the change and affected module.
- Include test evidence and known limitations.
- Update documentation/RTM when requirements or behavior change.
- Contain no secrets, local database files, generated binaries or unrelated formatting.
- Pass Maven build and automated tests.
- Be reviewed by a teammate before merge.

## 4. Definition of Done

A task is Done only when:
1. Acceptance criteria are met.
2. Code follows the module boundaries.
3. Tests pass locally and in CI.
4. Required reviews are approved.
5. Documentation is updated.
6. Jira ticket links to the merged PR and evidence.
7. No known Critical regression is introduced.

## 5. Coding conventions

- Use descriptive class/method names and small methods.
- Prefer immutable DTOs/value objects where practical.
- Use enums for fixed states and priorities.
- Keep SQL in repository classes or migration scripts.
- Use PreparedStatement for dynamic query values.
- Use try-with-resources for JDBC resources.
- Never catch and silently ignore exceptions.
- Avoid static global mutable state.
- Add comments for design intent, not for obvious syntax.

## 6. Git hygiene

Recommended ignored paths:
- `target/`
- `.idea/`, `.vscode/` local settings as agreed
- `.env`, `.env.*`, local properties and database credentials
- local database dumps containing non-sample data
- logs and generated reports unless intentionally stored as evidence

Keep only safe example configuration in Git (e.g. `.env.example` with empty placeholder values).

## 7. Integration rhythm

Integrate continuously in small PRs. Agree interfaces before parallel implementation: DTOs, entity keys, REST route contracts, repository method signatures, enum values and error formats. Run the complete Maven test suite before merging.
