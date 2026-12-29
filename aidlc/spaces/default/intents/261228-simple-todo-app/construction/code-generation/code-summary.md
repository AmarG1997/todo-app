# Code Summary: Simple To-Do App

All 14 steps of the plan are built. All tests, formatters and linters pass. The
finished app has not been started yet, and its Docker image has not been built.

## Files

| Where | What it is |
|-------|------------|
| `backend/pom.xml`, `backend/checkstyle.xml` | Java packages, build, formatter and linter |
| `backend/src/main/java/com/todoapp/controller/` | The API: tasks, summary, activity |
| `backend/src/main/java/com/todoapp/service/` | The rules: `TaskService`, `TaskSummary`, `OverdueChecker`, `ActivityLog`, `ActivityService` |
| `backend/src/main/java/com/todoapp/repository/` | The database: JPA, native SQL and JdbcTemplate |
| `backend/src/main/java/com/todoapp/model/`, `dto/`, `exception/`, `config/` | Tasks and events, API input and output, error answers, settings |
| `backend/src/main/resources/` | `application.yml` and the Flyway file that creates the two tables |
| `backend/src/test/java/com/todoapp/` | Java tests |
| `frontend/src/` | The two pages, their components, API calls and tests |
| `Dockerfile`, `.dockerignore`, `compose.yaml`, `.env.example` | Pack and start the app with PostgreSQL |
| `README.md` | How to run and test the app |
| `.gitignore` | Four lines added at the end |

## Key decisions

- An event is logged only after the change is really in the database.
- Each save logs one event for what you did. If that save also makes an Open task late, an Overdue event follows.
- When the app stops, `ActivityLog` has up to 8 seconds to save what is waiting.
- Java may use 128 MB for data, 128 MB for classes, 40 MB for compiled code and 10 MB for buffers. These are estimates; the next stage measures them.

## Tests

| Kind | Passed | Failed | Skipped |
|------|--------|--------|---------|
| Java unit tests | 83 | 0 | 0 |
| Database tests on a real PostgreSQL 18 | 15 | 0 | 0 |
| Page tests | 38 | 0 | 0 |

Spotless, Checkstyle, Prettier and ESLint report no problems.

## Not checked yet

No written test was left out. These need the finished container, so Build and Test checks them:

- FR8.1 and FR8.2: starting with one command, tasks that stay, port 5434
- FR9.1: pages and API in one container
- NFR1: less than 512 MB of memory
- NFR2: settings and password from `.env`

The pages have also not been opened in a real browser.

## Code review

The `code-reviewer` found 10 problems: none that must be fixed, 2 that should be, and 8 small ones.
Eight are fixed. The reviewer has not read the fixes again; the tests above ran after them.

| Problem | Result |
|---------|--------|
| An open edit form could disappear when its task no longer fitted the filter | Fixed, with a test |
| No page test for ticking, deleting or choosing the page | Tests added |
| Text typed while a task was being saved could be erased | Fixed, with a test |
| A title of only invisible characters was accepted | Fixed, with tests |
| The Overdue event was missing when an edit made a task late | Fixed, with a test |
| The warning when the app stops could show a wrong number | Fixed |
| A repository opened a transaction, against the project rules | Fixed |
| The README did not say that `npm run dev` expects port 8080 | Fixed |
| Memory limits may be tight | Open: measured in Build and Test |
| A tick can undo an edit made in another tab less than a minute earlier | Open: a full fix needs a new column in the `tasks` table |

All 11 React components, pages included, follow the component rules.

## Differences from the plan

- Four small extra files: `AllowedDueDate.java` (date range check), `DueDateReader.java` (refuses dates not written as `YYYY-MM-DD`), `LabelOptions.jsx` and `LoadStatus.jsx` (avoid copied code).
- 136 tests instead of about 80, because each wrong input counts as one test and the review added some.

## Later change: a board like Jira's

Built on 29 December 2026 from `ui-update-plan.md`. Only the pages changed. The
numbers above describe the first version; the page tests are now 51, so there
are 149 tests in total, and all pass.

- `TaskCard`, `BoardColumn` and `TaskBoard` replace `TaskRow` and `TaskList`. The other new components are `TaskDialog`, `SideMenu` and `PriorityBars`.
- `moveTask.js` decides which status a moved card gets. This small file was not in the plan.
- The form is locked while a task is being saved, because its window then closes. Before, you could keep typing.
- A quick drag was sometimes ignored in Chrome. The column now also answers the `dragenter` event, and there is a test for it.
- The React pages run on port 3000 while you work on the code.
- The new code has not been read by the `code-reviewer`.
