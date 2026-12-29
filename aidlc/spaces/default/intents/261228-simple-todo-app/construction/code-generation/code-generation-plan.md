# Code Plan: Simple To-Do App

## Summary

- Builds: a to-do app with two React pages, a Spring Boot API with seven addresses, a PostgreSQL database, and the Docker files that run it on your Mac
- Touches: new folders `backend/` and `frontend/`; new files `Dockerfile`, `.dockerignore`, `compose.yaml`, `.env.example` and `README.md`; four new lines at the end of `.gitignore`
- Tests: about 80 small tests: 45 for Java, 10 for the database code and 25 for the pages; only the 10 database tests need Docker, and they start and remove their own temporary PostgreSQL
- Adds: 1 column that no requirement asks for by name, `activity_events.task_title`; see Assumptions

## How the pieces fit together

```
[Your browser]  http://localhost:8080
      |
      v
+----------------------------------------------------------+
| App container (at most 384 MB)                           |
|                                                          |
|   React pages: Tasks and Summary                         |
|                                                          |
|   Controller:  takes a request and checks the input      |
|      |                                                   |
|      v                                                   |
|   Service:     the rules of the app                      |
|      |                                                   |
|      v                                                   |
|   Repository:  JPA, native SQL and JdbcTemplate          |
|                                                          |
|   Working in the background:                             |
|   OverdueChecker, once every minute                      |
|   ActivityLog, a queue with one worker                   |
+----------------------------------------------------------+
      |
      v
+----------------------------------------------------------+
| Database container (at most 128 MB)                      |
|                                                          |
|   PostgreSQL 18, on port 5434 of your Mac                |
|   Flyway creates the tables when the app starts          |
+----------------------------------------------------------+
```

Both limits together are 512 MB. JPA needs more memory than plain SQL, so the
next stage, Build and Test, measures what the app really uses. If 384 MB is too
tight, I show you the numbers first. The app's limit can then go up, but it
always stays under 512 MB (NFR1).

## What is used

| Part | Version | Note |
|------|---------|------|
| Java and Maven | 25 and 3.9 | Already on your Mac |
| Spring Boot | 4.2.1 | The newest version. It also picks the versions of Hibernate, Flyway and Testcontainers that fit together. |
| PostgreSQL | 18 | A proven version; 19 is only a few weeks old |
| React and Vite | 19.3 and 8.4 | The newest versions |
| Vitest, jsdom, Testing Library | 4.1, 27.4, 16.3 | Only for testing the pages; they work with the Node.js 20 on your Mac |
| Spotless and Checkstyle | 3.12 and 14.6 | Formatter and linter for Java |
| Prettier and ESLint | 3.10 and 10.17 | Formatter and linter for React |

## Choices made for you

- **Two kinds of Java test runs.** `mvn test` runs only the fast unit tests. `mvn verify` also runs the database tests, the formatter check and the linter, and needs Docker.
- **ESLint's own rules check your component style.** The popular extra package for React rules does not support ESLint 10 yet, and ESLint 9 is no longer maintained.
- **Two plain links instead of a routing library.** With only two pages, `/` and `/summary`, an extra library would add more to learn than it saves.
- **Error answers use Spring's standard format**, called `ProblemDetail`, so there is no home-made format to learn.
- **No extra API addresses.** The app has the seven you listed and nothing else.

## Steps

Each step says what it does in simple words first, and then the details. Java
files are in `backend/src/main/java/com/todoapp/`, with one folder for each
layer. Their tests are in the same folders under `backend/src/test/java/com/todoapp/`.

- [x] **Step 1: Set up the two projects**
  - In simple words: I create the folders and tell the tools what the app needs. Nothing works yet.
  - Files: `backend/pom.xml`, `TodoApplication.java`, `backend/src/main/resources/application.yml`, `frontend/package.json`, `frontend/package-lock.json`, `frontend/vite.config.js`, `frontend/index.html`, `.gitignore`
  - Java packages: `spring-boot-starter-webmvc` (the API), `spring-boot-starter-data-jpa` (JPA, Hibernate and JdbcTemplate), `spring-boot-starter-validation` (input checks), `spring-boot-starter-flyway` with `flyway-database-postgresql` (table changes) and `postgresql`. Page packages: `react`, `react-dom`, `vite` and `@vitejs/plugin-react`. Maven and `npm install` download them.
  - Settings come from variables: `PORT` (8080 when missing), `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` and `APP_TIME_ZONE` (`Asia/Kolkata` when missing). The JDBC URL is put together as `jdbc:postgresql://DB_HOST:DB_PORT/DB_NAME`. The password has no built-in value.
  - Hibernate gets the setting `validate`: it only checks that the tables fit the Java classes. It never creates or changes them.
  - `.gitignore` gets `.env`, `node_modules/`, `target/` and `dist/` at the end, so your password and generated files never end up in Git. The lines already there stay as they are.
  - While you develop, `npm run dev` passes `/api` calls on to port 8080.
  - Covers: NFR2, NFR9

- [x] **Step 2: Set up the tests, the formatters and the linters**
  - In simple words: before writing code, I make sure the tools that check the code can start.
  - Files: `backend/pom.xml`, `backend/checkstyle.xml`, `frontend/package.json`, `frontend/vite.config.js` (test part), `frontend/src/testSetup.js`, `frontend/eslint.config.js`, `frontend/.prettierignore`
  - Java test packages: `spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test` and `spring-boot-starter-flyway-test` (they bring JUnit and Mockito), `spring-boot-testcontainers`, `testcontainers-postgresql` and `testcontainers-junit-jupiter`.
  - Page test packages: `vitest`, `jsdom`, `@testing-library/react`, `@testing-library/dom` and `@testing-library/user-event`.
  - Java: Spotless formats the code with 4 spaces. Checkstyle checks the names, the length of methods, unused imports, empty `catch` blocks and the one-line comment on each class.
  - React: Prettier formats the code. ESLint (with `@eslint/js`, `globals` and `eslint-plugin-react-hooks`) checks that every component is an arrow function with a PascalCase name and fewer than 100 lines, and that only files in `src/api/` use `fetch`. I try each of these rules with one wrong example, to see that it really reports it.
  - The exact commands are in `unit-test-instructions.md`.
  - Covers: NFR4, NFR5, NFR10, NFR11

- [x] **Step 3: Describe a task and create the tables**
  - In simple words: I tell Java and the database what a task and an event look like, and write the rule for "late" in one single place.
  - Files: `model/Task.java`, `model/Priority.java`, `model/Status.java`, `model/ActivityEvent.java`, `model/EventType.java` and `backend/src/main/resources/db/migration/V1__create_tasks_and_activity_events.sql`
  - Table `tasks`: `id`, `title`, `due_date`, `priority`, `status` (FR1.1, FR2.1)
  - Table `activity_events`: `id`, `type` (FR6.1), `task_title` (see Assumptions), `happened_at` (FR7.2)
  - `Task` is a JPA entity, which is a Java class that stands for one row of a table. `ActivityEvent` is a plain record, because the activity works without JPA.
  - Flyway runs the SQL file once, when the app starts for the first time, and remembers that it has run.
  - The rule: a task that is not Done is Overdue when its due date is before today, and Open otherwise. It is one method in `Status`, and the Java code uses it everywhere.
  - As a second safety net, the database itself refuses missing values, titles over 200 characters, and an unknown priority, status or event type.
  - Covers: FR2.1, FR2.2, FR2.3, NFR9

- [x] **Step 4: Test the rule for "late"**
  - In simple words: I check that a task due yesterday is Overdue, that tasks due today and tomorrow are Open, and that a Done task stays Done.
  - Files: `model/StatusTest.java`
  - Covers: FR2.2, FR2.3, NFR4

- [x] **Step 5: Read and write the database**
  - In simple words: these two files are the only ones that talk to PostgreSQL. A short comment in each place says which style it is and when to use it.
  - Files: `repository/TaskRepository.java`, `repository/ActivityRepository.java`

    | Place | Style | What it does |
    |-------|-------|--------------|
    | `TaskRepository` | JPA with Hibernate | Reads, saves and deletes tasks. Hibernate writes the SQL for you. |
    | `findOverdueTasks` in `TaskRepository` | Native SQL | Finds the late tasks with SQL written by hand and the parameter `:today` |
    | `ActivityRepository` | JdbcTemplate | Saves an event and reads the 10 latest, with plain SQL and `?` parameters |

  - Your text is always sent separately from the SQL command, so nobody can sneak a command in through a title (this attack is called SQL injection).
  - Marking a task Overdue only works while the task is still Open and late. If you complete or change it at that very moment, your change wins.
  - Covers: FR1.1, FR1.7, FR7.2, NFR3, NFR6, NFR7

- [x] **Step 6: Test the database code on a real PostgreSQL**
  - In simple words: Testcontainers starts a temporary PostgreSQL in Docker, runs these tests on it and removes it again. Docker must be running on your Mac.
  - Files: `repository/PostgresTestConfig.java` (describes the temporary PostgreSQL), `repository/TaskRepositoryIT.java`, `repository/ActivityRepositoryIT.java`
  - Checked: the Flyway file creates the tables, and they fit the Java classes. The native query finds only late tasks, the earliest first, and leaves out tasks that are due today or Done. The activity query returns the 10 latest events, newest first. A title that looks like an SQL command is saved as plain text.
  - The temporary PostgreSQL gets a free port. A small helper container (`testcontainers/ryuk`) cleans up afterwards. The first run downloads both images. Nothing here uses 5433, 6379 or a decentcare container.
  - Covers: FR1.7, FR2.1, FR7.2, NFR3, NFR5, NFR9

- [x] **Step 7: Write the rules of the app**
  - In simple words: this is the heart of the app, with the three small classes you asked for.
  - Files: `service/TaskSummary.java`, `service/OverdueChecker.java`, `service/ActivityLog.java`, `service/TaskService.java`, `service/ActivityService.java`, `dto/TaskRequest.java`, `dto/TaskResponse.java`, `dto/SummaryResponse.java`, `dto/ActivityResponse.java`, `exception/TaskNotFoundException.java`, `config/AppConfig.java`
  - **TaskSummary** loads the tasks with JPA and counts them with Java streams, by status and by priority. A group without tasks counts as 0.
  - **OverdueChecker** runs on a scheduled background thread (Spring's `@Scheduled`), once at the start and then every minute. It takes today's date in your time zone, marks Open tasks with an earlier due date as Overdue, and tells ActivityLog. If one check fails, it writes the error to the app's log and tries again a minute later.
  - **ActivityLog** has a `BlockingQueue` with room for 1,000 events and one worker thread. Adding an event only drops it in the queue, so your click never waits for it. The worker saves the events one by one, in order. If saving one fails, it writes the error to the app's log and goes on with the next. If the queue is ever full, the event is left out and a warning is written to the log. When the app stops normally, the worker first saves what is still waiting.
  - **TaskService** lists, adds, changes and deletes tasks and sets the right status. It tells ActivityLog what happened only after the change has reached the database. Saving a task without changing anything writes no event.
  - **ActivityService** gets the 10 latest events for the API.
  - **TaskRequest** is what the browser sends. It holds the input checks for the title, the due date, the priority and the status. The three `...Response` records are what the app sends back, so the JPA entity never leaves the service.
  - **AppConfig** sets the time zone for "today" and switches the timer on.
  - Covers: FR1.2, FR1.3, FR1.4, FR1.5, FR1.7, FR2.3, FR3.1, FR3.2, FR3.3, FR4.1, FR5.1, FR5.2, FR6.1, FR6.2, FR7.1, NFR6, NFR7

- [x] **Step 8: Test the rules of the app**
  - In simple words: each class gets a few small checks, including what happens when something goes wrong.
  - Files: `service/TaskSummaryTest.java`, `service/OverdueCheckerTest.java`, `service/ActivityLogTest.java`, `service/TaskServiceTest.java`, `service/ActivityServiceTest.java`, `dto/TaskRequestTest.java`
  - Mockito stands in for the database, so these tests need neither a database nor Docker. The clock is fixed, so they give the same result every day.
  - Covers: FR1.2 to FR1.5, FR1.7, FR2.3, FR3.1 to FR3.3, FR4.1, FR5.1, FR5.2, FR6.1, FR6.2, FR7.1, NFR4

- [x] **Step 9: Open the API**
  - In simple words: this is the door between the pages and the rules. It takes a request, calls the right class and sends back an answer.
  - Files: `controller/TaskController.java`, `controller/SummaryController.java`, `controller/ActivityController.java`, `exception/GlobalExceptionHandler.java`, `config/WebConfig.java`
  - The seven addresses and their answers:

    | Request | Answer |
    |---------|--------|
    | `GET /api/tasks` | 200 and all tasks, earliest due date first |
    | `GET /api/tasks/overdue` | 200 and only the late tasks, earliest due date first |
    | `POST /api/tasks` | 201 and the new task |
    | `PUT /api/tasks/{id}` | 200 and the changed task |
    | `DELETE /api/tasks/{id}` | 204, no content |
    | `GET /api/summary` | 200 with `byStatus` and `byPriority` |
    | `GET /api/activity` | 200 and the 10 latest events, newest first |
    | Wrong input, on any of them | 400 and a message for the wrong field |
    | A task id that does not exist | 404 |
    | Anything unexpected | 500 and "Something went wrong" |

  - A task looks like this: `{"title": "Buy milk", "dueDate": "2027-01-10", "priority": "HIGH", "status": "DONE"}`. When you change a task, `DONE` means ticked. `OPEN` and `OVERDUE` both mean not ticked, and the app works out which of the two is right. Without a status, the tick stays as it is. When you add a task, the status is ignored.
  - `GlobalExceptionHandler` is the one place that turns errors into answers. An unexpected error is written to the app's log, and the browser never sees the technical details.
  - `WebConfig` makes a page reload on `/summary` work.
  - Covers: FR1.1 to FR1.5, FR1.7, FR3.4, FR7.1, FR7.2, FR9.1, NFR3, NFR7, NFR8

- [x] **Step 10: Test the API**
  - In simple words: I send pretend requests and check the answers: the normal one, 400, 404 and 500.
  - Files: `controller/TaskControllerTest.java`, `controller/SummaryControllerTest.java`, `controller/ActivityControllerTest.java`
  - Covers: FR1.1 to FR1.5, FR1.7, FR3.2 to FR3.4, FR7.1, FR7.2, NFR3, NFR8

- [x] **Step 11: Build the two pages**
  - In simple words: this is the part you see and click.
  - Files, in `frontend/src/`: `main.jsx`, `styles.css`, `api/request.js`, `api/taskApi.js`, `api/summaryApi.js`, `hooks/useServerData.js`, `utils/filterTasks.js`, `utils/labels.js`, `pages/TasksPage.jsx`, `pages/SummaryPage.jsx`, and in `components/`: `App.jsx`, `TaskForm.jsx`, `TaskFilter.jsx`, `TaskList.jsx`, `TaskRow.jsx`, `CountList.jsx`, `ActivityList.jsx`
  - Every component is a small arrow function in its own file. Only the files in `api/` talk to the server.
  - **Tasks page:** a form to add a task, two menus to filter by status and priority, and the list. Each task has a tick box, its title, due date, priority and status, and the buttons Edit and Delete. Edit opens the same form in place of the task. Delete asks first.
  - **Summary page:** three totals (Open, Done, Overdue) and the number of tasks for each priority from `/api/summary`, and the 10 latest events with their time from `/api/activity`.
  - Both pages say when data is loading, when there is nothing yet, and when something went wrong. Messages from the server are shown on the page.
  - Both pages load fresh data every minute, so a task turns Overdue on the screen without a reload.
  - The pages fit small screens and work with the keyboard. Status and priority are always written as words, not only shown as a colour. Buttons and fields have a fixed name for tests (`data-testid`).
  - Covers: FR1.1 to FR1.6, FR3.4, FR7.3, NFR11

- [x] **Step 12: Test the pages**
  - In simple words: I check the filter, the form, the buttons and the four states of each page (normal, loading, empty and error) in a simulated browser.
  - Files, in `frontend/src/`: `utils/filterTasks.test.js`, `api/request.test.js`, `components/TaskForm.test.jsx`, `components/TaskRow.test.jsx`, `pages/TasksPage.test.jsx`, `pages/SummaryPage.test.jsx`
  - Covers: FR1.1 to FR1.6, FR3.4, FR7.3

- [x] **Step 13: Pack it for Docker**
  - In simple words: I write the recipe that puts the pages and the Java app into one container, and the file that starts it together with PostgreSQL.
  - Files: `Dockerfile`, `.dockerignore`, `compose.yaml`, `.env.example`
  - The `Dockerfile` has three parts: build the pages with Node.js 24, build the Java app with the pages inside it, and copy only the finished app into a small Java 25 image. Node.js is not in the final container.
  - Java gets fixed memory limits for its data and for everything else, so the app container stays under 384 MB.
  - `compose.yaml` names the project `todo-app`, so its containers, network and storage are its own. PostgreSQL is on port 5434 and the app on port 8080, and both can be opened only from your Mac. Tasks are kept in a Docker volume. Nothing in the file mentions decentcare, 5433 or 6379.
  - `.env.example` shows which settings belong in `.env`, without a real password. You create `.env` before the first start, and I show you the command then. If port 8080 is ever taken, `APP_PORT` in `.env` changes it.
  - This step only writes the files. It starts no container.
  - Covers: FR8.1, FR8.2, FR9.1, NFR1, NFR2

- [x] **Step 14: Write the README and check everything once more**
  - In simple words: I write down how to run and test the app. Then I run the formatters, the linters and all tests again, and remove anything unused.
  - Files: `README.md`
  - Covers: NFR10, NFR12

## After the build

- The `code-reviewer` subagent reads all the new code. Real problems are fixed, and I tell you what it found.
- I check every React component against your rules and tell you about anything that does not follow them.

## What this plan does not do

- It does not start the app or its database. Only the database tests start temporary containers, and they remove them again.
- It never uses AWS or another cloud, and it never touches the decentcare containers.
- It does not commit to Git, connect to a Git remote, push or deploy.
- The app is first started on your Mac in the next stage, Build and Test, and I ask you before that.

## Assumptions

- `activity_events.task_title` (Step 3): each event keeps a copy of the task's title. Without it, the recent activity could not say which task was meant, and a deleted task would leave an event with no name. This means the title of a deleted task can still show up in the recent activity.

## Testing Contract

```json
{
  "version": 1,
  "methodology": "test-after",
  "source": "org",
  "ordering": "implement each applicable testable layer, then write and run that layer's tests.",
  "scope": "express",
  "test_strategy": "minimal",
  "project_type": "greenfield",
  "applicable_notes": [
    {
      "layer": "org",
      "text": "We treat tests as a first-class deliverable in every Bolt. The specific\nmethodology (TDD, BDD, ATDD, or classic test-after) is affirmed at\npractices-discovery and recorded in `team.md` under this heading with explicit\n`Methodology` and `Ordering` fields; Code Generation resolves those fields\nindependently from coverage, tooling, and scope notes.\n\nWhen no posture has been affirmed, our default per scope is:\n- **Methodology**: test-after\n- **Ordering**: implement each applicable testable layer, then write and run\n  that layer's tests.\n- `mvp`, `enterprise`, `feature`, `infra` add an 80% line-coverage\n  floor and CI execution before merge.\n- `bugfix`, `security-patch` add a targeted regression for the specific\n  bug/vulnerability and require the existing suite to remain green.\n- `express` uses the Minimal strategy: requirement-driven unit tests (one per\n  requirement, with a happy-path floor per component); existing tests remain\n  green.\n- `poc`, `refactor`, `workshop`, `classic` add no extra new-test floor and require the\n  existing suite to remain green.\n\nThe active `Test Strategy` still applies in every scope and determines test\nvolume/types. Scope floors are additive; they never reduce or replace the\nselected strategy.\n\nBuild and Test verifies defined coverage floors and affirmed quality targets;\nthey may not be weakened to make a step pass.\n\nAffirm a stricter posture in `team.md` if the team commits to one."
    },
    {
      "layer": "project",
      "text": "- Every class with logic has unit tests. They run without a database and without Docker.\n- Test the normal case and at least two wrong or unusual cases.\n- Test the native query and the JdbcTemplate query against a real PostgreSQL, with Testcontainers.\n- Never skip or weaken a test to make it pass."
    }
  ],
  "obligations": {
    "strategy": "minimal",
    "strategy_volume": [
      "One verifiable test per requirement at the narrowest effective level.",
      "At least one happy-path unit test per component.",
      "Unit tests are the default; a bugfix/security scope floor may require an integration or E2E regression when that is the narrowest level that reproduces the defect."
    ],
    "scope_floor": [
      "Keep the existing test suite green.",
      "This scope adds no extra new-test floor beyond the selected test strategy."
    ],
    "combination_rule": "Apply every selected-strategy obligation and every scope-floor obligation; neither replaces the other, and a targeted scope regression may add the narrowest necessary test type beyond the strategy default."
  },
  "plan_profile": {
    "methodology": "test-after",
    "runner_step": "Bootstrap the minimal test runner/configuration and record the exact unit-scoped command.",
    "runner_ready_before_first_test": true,
    "testable_layers": [
      "Data model / database behavior",
      "Repository / data access",
      "Business logic",
      "API / endpoint",
      "Frontend behavior"
    ],
    "steps": [
      "Project structure and production configuration skeleton.",
      "Bootstrap the minimal test runner/configuration and record the exact unit-scoped command.",
      "Data model / database behavior - implement.",
      "Data model / database behavior - write and run its tests after implementation.",
      "Repository / data access - implement.",
      "Repository / data access - write and run its tests after implementation.",
      "Business logic - implement.",
      "Business logic - write and run its tests after implementation.",
      "API / endpoint - implement.",
      "API / endpoint - write and run its tests after implementation.",
      "Frontend behavior - implement.",
      "Frontend behavior - write and run its tests after implementation.",
      "Environment/build configuration.",
      "Documentation and traceability."
    ]
  },
  "input_sha256": "sha256:54241dce8b45619e70b9f400f06a796701e0375d9d8947c6861564b84360ad3b",
  "contract_sha256": "sha256:b8ad2e38651a8b98caca33564533dfc6a81632f5476891cf320890cbeebad8e2"
}
```
