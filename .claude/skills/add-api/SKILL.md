---
name: add-api
description: Adds a new REST API address to the Spring Boot backend, with input checks and tests. Use it when the user asks for a new API, endpoint or backend feature.
argument-hint: "[method, address and what it does]"
---

# Add a new API

What to add: $ARGUMENTS

If nothing is named above, ask what the API should do.

First read `aidlc/spaces/default/memory/project.md`, `.claude/rules/java.md` and `.claude/rules/sql.md`. Then look at an API that already exists and build the new one the same way.

## 1. Plan it

Write a short plan in simple words:

- the method and address, such as `GET /api/tasks/today`
- the input, with the limits for each field
- the answers: the normal one, 400 for bad input, and 404 when something does not exist
- the database style (JPA, native query, JdbcTemplate or streams) and why it fits
- the files you will create or change

Show the plan and wait for approval. Write no code before that.

## 2. Build it, from the database up

1. **Database**: if a table has to change, add a new Flyway file. Never edit an old one.
2. **Repository**: write the query with parameters. Add the comment that names the database style and says when to use it.
3. **DTOs**: one record for the input, with the checks on it, and one for the answer. Never return the entity.
4. **Service**: write the rules of the app.
5. **Controller**: take the input with `@Valid`, call the service and return the DTO.
6. **Errors**: throw an exception with a clear name. The global exception handler turns it into the answer. Change the handler only for a new kind of error.

## 3. Test it

- **Service**: unit tests without a database, for the normal case and at least two wrong or unusual cases.
- **API**: the normal answer, 400 for bad input and, if it takes an id, 404 for an unknown id.
- **Native query or JdbcTemplate**: a test against a real PostgreSQL, with Testcontainers.

## 4. Check it

1. Run the formatter, the linter and all tests. The commands are in `README.md`.
2. Ask the `code-reviewer` subagent to check the new and changed files. Fix the problems it finds.
3. If a page needs the API, add its call to `frontend/src/api/`.

## 5. Explain it

Say in simple words what each new file does, and show the test results. Ask before you make a Git commit. Never push.
