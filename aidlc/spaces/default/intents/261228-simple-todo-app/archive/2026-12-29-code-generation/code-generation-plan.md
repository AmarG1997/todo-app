# Code Plan: Simple To-Do App

## Summary

- Builds: a to-do app with two React pages, a Spring Boot API, a PostgreSQL database, and the Docker files that run it on your Mac
- Touches: new folders `backend/` and `frontend/`; new files `Dockerfile`, `.dockerignore`, `compose.yaml`, `.env.example` and `.env`; four new lines at the end of `.gitignore`
- Tests: about 25 small unit tests (20 for Java, 5 for React); none of them needs a database
- Adds: 1 column that no requirement asks for by name, `activity_events.task_title`; see Assumptions

## How the pieces fit together

```
[Your browser]  http://localhost:8080
      |
      v
+--------------------------------------------------+
| App container (at most 384 MB)                   |
|                                                  |
|   React pages:    Tasks, Summary                 |
|   REST API:       /api/tasks, /api/summary       |
|   OverdueChecker: its own thread, every minute   |
|   ActivityLog:    a queue and one worker thread  |
+--------------------------------------------------+
      |
      v
+--------------------------------------------------+
| Database container (at most 128 MB)              |
|                                                  |
|   PostgreSQL 18, on port 5434 of your Mac        |
+--------------------------------------------------+
```

Both limits together are 512 MB, so the whole thing stays within your memory
limit, not only the app.

## What is used

| Part | Version | Note |
|------|---------|------|
| Java | 25 | Already on your Mac |
| Spring Boot | 4.2.1 | The newest stable version |
| Maven | 3.9 | Already on your Mac |
| PostgreSQL | 18 | A proven version; 19 is only a few weeks old |
| React | 19.3 | The newest version |
| Vite | 8.4 | The newest version |
| Vitest, jsdom, Testing Library | 4.1, 27.4, 16.3 | Only for testing the pages; these versions work with the Node.js 20 on your Mac |

## Choices made for you

- **Plain SQL instead of JPA.** The app talks to the database with short SQL commands that you can read (Spring's `JdbcClient`). JPA is a popular tool that writes the SQL for you, but it hides what happens and needs more memory.
- **Two plain links instead of a routing library.** With only two pages, `/` and `/summary`, an extra library would add more to learn than it saves.
- **One `schema.sql` file creates the tables** if they are missing. A tool for changing tables later (a migration tool) can be added when the tables really need to change.
- **No extra API addresses.** The app has the five you listed and nothing else.

## Steps

Each step says what it does in simple words first, and then the details.

- [ ] **Step 1: Set up the two projects**
  - In simple words: I create the folders and tell the tools what the app needs. Nothing works yet.
  - Files: `backend/pom.xml`, `backend/src/main/java/com/todoapp/TodoApplication.java`, `backend/src/main/resources/application.yml`, `frontend/package.json`, `frontend/package-lock.json`, `frontend/vite.config.js`, `frontend/index.html`, `.gitignore`
  - Java packages: `spring-boot-starter-webmvc`, `spring-boot-starter-jdbc`, `postgresql`, and `spring-boot-starter-webmvc-test` for tests. Page packages: `react`, `react-dom`, and for building and testing `vite`, `@vitejs/plugin-react`, `vitest`, `jsdom`, `@testing-library/react`, `@testing-library/dom`. Maven and `npm install` download them.
  - Settings come from variables: `PORT` (8080 when missing), `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` and `APP_TIME_ZONE` (`Asia/Kolkata` when missing). The JDBC URL is put together as `jdbc:postgresql://DB_HOST:DB_PORT/DB_NAME`. The password has no built-in value.
  - `.gitignore` gets `.env`, `node_modules/`, `target/` and `dist/` at the end, so your password and generated files never end up in Git. The lines already there stay as they are.
  - While you develop, `npm run dev` passes `/api` calls on to port 8080.
  - Covers: NFR2

- [ ] **Step 2: Set up the test tools**
  - In simple words: before writing code, I make sure the tools that check the code can start.
  - Files: `frontend/vite.config.js` (test part), `frontend/src/testSetup.js`
  - JUnit for Java comes with Spring Boot. Vitest tests the pages in a simulated browser. The exact commands are in `unit-test-instructions.md`.
  - Covers: NFR4

- [ ] **Step 3: Describe a task and create the tables**
  - In simple words: I tell Java and the database what a task looks like, and write the rule for "late" in one single place.
  - Files, in `backend/src/main/java/com/todoapp/`: `Task.java`, `Priority.java`, `Status.java`, `ActivityEvent.java`, `EventType.java`; and `backend/src/main/resources/schema.sql`
  - Table `tasks`: `id`, `title`, `due_date`, `priority`, `status` (FR1.1, FR2.1)
  - Table `activity_events`: `id`, `type` (FR6.1), `task_title` (see Assumptions), `happened_at` (FR7.1)
  - The rule: a task that is not Done is Overdue when its due date is before today, and Open otherwise. Every other class uses this one method.
  - As a second safety net, the database itself refuses an unknown priority or status.
  - Covers: FR2.1, FR2.2, FR2.3

- [ ] **Step 4: Test the rule for "late"**
  - In simple words: I check that a task due yesterday is Overdue, and that tasks due today and tomorrow are Open.
  - Files: `backend/src/test/java/com/todoapp/TaskTest.java`
  - Covers: FR2.2

- [ ] **Step 5: Read and write the database**
  - In simple words: these classes are the only ones that talk to PostgreSQL.
  - Files: `TaskRepository.java` (a short list of what can be done with tasks), `JdbcTaskRepository.java` (the SQL for that list), `ActivityRepository.java` (save one event, read the 10 latest)
  - Your text is always sent separately from the SQL command, so nobody can sneak a command in through a title (this attack is called SQL injection).
  - Marking a task Overdue only works while the task is still Open with the same due date. If you complete or change it at that very moment, your change wins.
  - No unit test here, because the unit tests run without a database. The SQL is checked against the real PostgreSQL in the next stage, Build and Test. For the other tests, `backend/src/test/java/com/todoapp/InMemoryTaskRepository.java` stands in for the database with a simple list.
  - Covers: FR1.1, NFR3

- [ ] **Step 6: Write the rules of the app**
  - In simple words: this is the heart of the app, with the three small classes you asked for and two helpers.
  - Files: `TaskSummary.java`, `OverdueChecker.java`, `ActivityLog.java`, `TaskValidator.java`, `TaskService.java`, `TaskRequest.java`, `InvalidTaskException.java`, `TaskNotFoundException.java`
  - **TaskSummary** gets a list of tasks and counts them with Java streams, by status and by priority. A group without tasks counts as 0.
  - **OverdueChecker** has one scheduled background thread. It runs once at the start and then every minute. It takes today's date in your time zone, marks Open tasks with an earlier due date as Overdue, and tells ActivityLog. If one check fails, it writes the error to the app's log and tries again a minute later.
  - **ActivityLog** has a `BlockingQueue` with room for 1,000 events and one worker thread. Adding an event only drops it in the queue, so your click never waits for it. The worker saves the events one by one, in order. If saving one fails, it writes the error to the app's log and goes on with the next. If the queue is ever full, the event is left out and a warning is written to the log. When the app stops normally, the worker first saves what is still waiting.
  - **TaskValidator** checks everything the browser sends (FR3.1 to FR3.3) and lists every wrong field at once, not only the first.
  - **TaskService** adds, changes and deletes tasks, sets the right status and tells ActivityLog what happened. Saving a task without changing anything writes no event.
  - Covers: FR1.2, FR1.3, FR1.4, FR1.5, FR2.3, FR3.1, FR3.2, FR3.3, FR4.1, FR5.1, FR5.2, FR6.1, FR6.2

- [ ] **Step 7: Test the rules of the app**
  - In simple words: each class gets a few small checks, including what happens when something goes wrong.
  - Files, in `backend/src/test/java/com/todoapp/`: `TaskSummaryTest.java`, `OverdueCheckerTest.java`, `ActivityLogTest.java`, `TaskValidatorTest.java`, `TaskServiceTest.java`
  - The clock in these tests is fixed, so they give the same result every day.
  - Covers: FR1.2 to FR1.5, FR2.3, FR3.1 to FR3.3, FR4.1, FR5.1, FR5.2, FR6.1, FR6.2, NFR4

- [ ] **Step 8: Open the API**
  - In simple words: this is the door between the pages and the rules. It takes a request, calls the right class and sends back an answer.
  - Files: `TaskController.java`, `SummaryController.java`, `ApiErrorHandler.java`, `AppConfig.java`
  - The five addresses and their answers:

    | Request | Answer |
    |---------|--------|
    | `GET /api/tasks` | 200 and all tasks, earliest due date first |
    | `POST /api/tasks` | 201 and the new task |
    | `PUT /api/tasks/{id}` | 200 and the changed task |
    | `DELETE /api/tasks/{id}` | 204, no content |
    | `GET /api/summary` | 200 with `byStatus`, `byPriority` and `recentActivity` (10 latest) |
    | Wrong input, on any of them | 400 and a message for each wrong field |
    | A task id that does not exist | 404 |

  - A task looks like this: `{"title": "Buy milk", "dueDate": "2027-01-10", "priority": "HIGH", "status": "DONE"}`. When you change a task, `DONE` means ticked. `OPEN` and `OVERDUE` both mean not ticked, and the app works out which of the two is right. When you add a task, the status is not needed and is ignored.
  - An unexpected error is written to the app's log. The browser only sees "Something went wrong", never the technical details.
  - `AppConfig` starts and stops the two background threads, and makes a page reload on `/summary` work.
  - Covers: FR1.1 to FR1.5, FR3.4, FR7.1, FR9.1, NFR3

- [ ] **Step 9: Test the API**
  - In simple words: I send pretend requests and check the answers.
  - Files: `backend/src/test/java/com/todoapp/TaskApiTest.java`
  - Covers: FR1.1, FR1.5, FR3.4, FR7.1, NFR3

- [ ] **Step 10: Build the two pages**
  - In simple words: this is the part you see and click.
  - Files, in `frontend/src/`: `main.jsx`, `App.jsx`, `api.js`, `labels.js`, `filterTasks.js`, `pages/TasksPage.jsx`, `pages/SummaryPage.jsx`, `components/TaskForm.jsx`, `components/TaskRow.jsx`, `styles.css`
  - **Tasks page:** a form to add a task, two menus to filter by status and priority, and the list. Each task has a tick box, its title, due date, priority and status, and the buttons Edit and Delete. Edit opens the same form in place of the task. Delete asks first.
  - **Summary page:** three totals (Open, Done, Overdue), the number of tasks for each priority, and the 10 latest events with their time.
  - Both pages load fresh data every minute, so a task turns Overdue on the screen without a reload.
  - Messages from the server are shown on the page. If the app cannot be reached, the page says so.
  - The pages fit small screens and work with the keyboard. Status and priority are always written as words, not only shown as a colour.
  - Covers: FR1.1 to FR1.6, FR3.4, FR7.1

- [ ] **Step 11: Test the pages**
  - In simple words: I check the filter, the list, the error message and the totals in a simulated browser.
  - Files, in `frontend/src/`: `filterTasks.test.js`, `pages/TasksPage.test.jsx`, `pages/SummaryPage.test.jsx`
  - Covers: FR1.1, FR1.4, FR1.6, FR3.4, FR7.1

- [ ] **Step 12: Pack it for Docker**
  - In simple words: I write the recipe that puts the pages and the Java app into one container, and the file that starts it together with PostgreSQL.
  - Files: `Dockerfile`, `.dockerignore`, `compose.yaml`, `.env.example`, `.env`
  - The `Dockerfile` has three parts: build the pages with Node.js 24, build the Java app with the pages inside it, and copy only the finished app into a small Java 25 image. Node.js is not in the final container.
  - Java gets fixed memory limits (128 MB for its data, and limits for everything else), so the app container stays under 384 MB.
  - `compose.yaml` names the project `todo-app`, so its containers, network and storage are its own. PostgreSQL is on port 5434 and the app on port 8080, and both can be opened only from your Mac. Tasks are kept in a Docker volume. Nothing in the file mentions decentcare, 5433 or 6379.
  - `.env` holds a random database password made for you. It stays on your Mac. `.env.example` shows what belongs in it, without a real password. If port 8080 is ever taken, `APP_PORT` in `.env` changes it.
  - This step only writes the files. It starts no container.
  - Covers: FR8.1, FR8.2, FR9.1, NFR1, NFR2

- [ ] **Step 13: Check everything once more**
  - In simple words: I run all the tests again, remove anything unused, and make sure every class starts with a short comment that says what it does in simple words.
  - Files: no new ones
  - Covers: NFR4

## What this plan does not do

- It does not start, stop or change any container, and it never touches the decentcare ones.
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
