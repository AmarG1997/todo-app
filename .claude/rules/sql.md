---
paths:
  - "**/*.sql"
---

# SQL rules

These add detail to the main rules in `aidlc/spaces/default/memory/project.md`.

## Flyway files

- Every database change is a new file in `backend/src/main/resources/db/migration/`, named like `V2__add_task_notes.sql`.
- Never edit a file that has already run. Flyway notices it and stops the app. Write a new file instead.
- Start with a short comment that says what the file changes and why.
- Ask me before a change that deletes data, such as `DROP`, `DELETE` or `TRUNCATE`.

## Names and layout

- Use `snake_case`, and plural names for tables: `tasks`, `due_date`.
- Write SQL words in capitals, and one column on each line.
- Name the columns you need. Never use `SELECT *`.

## Safety

- Let the database check the data too: `NOT NULL`, `CHECK` and a length limit for text.
- Never put passwords or real personal data in an SQL file.

## Tests

- Run every new file against a real PostgreSQL, with Testcontainers, before you show it to me.
