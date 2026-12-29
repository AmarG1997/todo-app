---
paths:
  - "**/*.java"
---

# Java rules

These add detail to the main rules in `aidlc/spaces/default/memory/project.md`.

## Layers

- **Controller**: takes the request, checks the input with `@Valid`, calls one service method and returns a DTO.
- **Service**: holds the rules of the app, opens the transaction and turns entities into DTOs.
- **Repository**: the only place that talks to the database.
- **DTO**: a record, such as `TaskRequest` or `TaskResponse`.

## Which database style

| Style | When to use it |
|-------|----------------|
| JPA with Hibernate | To read and save whole objects, such as one task |
| Native query in the JPA repository | When the result is still tasks, but you want to write the SQL yourself |
| JdbcTemplate | For a list or a report that needs no entity |
| Java streams | To count or group a short list that is already loaded. For a long list, count in SQL. |

Pass values as parameters: `:today` in a native query, `?` in JdbcTemplate.

## Names and clean code

- Classes are nouns (`OverdueChecker`), methods are verbs (`markLateTasks`), constants are `UPPER_CASE`.
- Get what a class needs through its constructor, and keep the fields `final`.
- Return early instead of putting `if` inside `if`.
- Return an empty list, never `null`. Use `Optional` when one result can be missing.

## Input and errors

- Put the checks on the request DTO (`@NotBlank`, `@Size`, `@NotNull`). Use exact types, such as `LocalDate` and enums.
- Throw an exception with a clear name, such as `TaskNotFoundException`. The global handler (`@RestControllerAdvice`) answers 400 for bad input, 404 for something that does not exist, and 500 for anything unexpected.
- Never leave a `catch` block empty. In a background thread, log the error and keep the thread running.

## Tests

- Name a test after what should happen: `marksLateOpenTaskAsOverdue`.
- Test each API for the normal answer, for bad input (400) and, if it takes an id, for an unknown id (404).
- Use a fixed `Clock` for dates. Never wait with `Thread.sleep`.
