# Requirements: Simple To-Do App

This is the list of what the app must do. Each line can be checked with a clear
yes or no.

The tag at the end of a line says where it comes from:

- `[desc]`: your request
- `[Q1]`, `[Q2]`: your answer to that question
- `[change 1]`: the first change you asked for: "No cloud for now. Do not use Render or any other cloud, and do not create render.yaml. The only deployment target is Docker on my Mac, using Docker Compose. Keep everything else the same."
- `[change 2]`: the second change you asked for, on 29 December 2026: "Before you write any code, update the requirements and set up the project rules." It sets the database styles, the coding practices and the React component style.
- `[change 3]`: the third change you asked for, on 29 December 2026: "i see UI is too simple can you update the UI like JIRA". You approved its plan the same day.
- `[change 4]`: the fourth change you asked for, on 29 December 2026: "run react on 3000 and run java on 8080"
- `[assumption]`: something I filled in, listed again under Assumptions so you can correct it

## Intent Analysis

You want a small to-do app for one person. It should show what is open, what is
done and what is late, without you having to work that out yourself. It runs on
your Mac in Docker, and nowhere else for now. You are also learning, so the code
should stay small and easy to read, and it reaches the database in several
styles on purpose.

The app is a success when:

- one command starts it on your Mac
- you can add, edit, complete, delete and filter tasks in the browser
- late tasks are marked Overdue without you doing anything
- the pages and the API run together in one app container
- you can see each database style in the code, with a comment that says when to use it

## Functional Requirements

### FR1: Work with tasks

The Tasks page does FR1.1 to FR1.6 through the REST API.

- **FR1.1** See tasks: `GET /api/tasks` returns every task with its id, title, due date, priority and status. `[desc]`
- **FR1.2** Add a task: `POST /api/tasks` with a title, due date and priority saves the task and answers 201. A new task is Open, or Overdue if its due date has already passed. `[desc]` `[assumption]`
- **FR1.3** Edit a task: `PUT /api/tasks/{id}` changes the title, due date and priority. `[desc]`
- **FR1.4** Complete a task: ticking a task makes it Done. Un-ticking it makes it Open again, or Overdue if its due date has passed. This also uses `PUT /api/tasks/{id}`. `[desc]` `[Q2]`
- **FR1.5** Delete a task: `DELETE /api/tasks/{id}` removes it and answers 204. `[desc]`
- **FR1.6** Filter tasks: the Tasks page can show only one status, only one priority, or both together. `[desc]` `[assumption]`
- **FR1.7** See late tasks: `GET /api/tasks/overdue` returns every task that is not Done and whose due date has passed, with the earliest due date first. `[change 2]` `[assumption]`

### FR2: Task status rules

- **FR2.1** Every task has a title, a due date, a priority (Low, Medium, High) and a status (Open, Done, Overdue). The due date is a day, with no time. `[desc]` `[Q1]`
- **FR2.2** A task that is not Done becomes Overdue when the day after its due date starts. A task due today is still Open. `[Q1]`
- **FR2.3** The app chooses between Open and Overdue from the due date. You never set Overdue by hand. Moving the due date of an Overdue task to today or later makes it Open again. `[desc]` `[assumption]`

### FR3: Check all input

There is no login, so the server checks everything it receives. The browser
checks are only for comfort.

- **FR3.1** Title: 1 to 200 characters after removing spaces at both ends, with no hidden control characters. `[desc]` `[assumption]`
- **FR3.2** Due date: a real date written as `YYYY-MM-DD`, from 2000-01-01 to 2100-12-31. `[desc]` `[assumption]`
- **FR3.3** Priority and status: only the values listed in FR2.1. `[desc]`
- **FR3.4** Bad input is answered with 400 and a message that names the wrong field, and nothing is saved. A task id that does not exist is answered with 404. The page shows the message. `[desc]`

### FR4: TaskSummary class

- **FR4.1** It uses Java streams to count tasks by status and by priority. A status or priority with no tasks is shown as 0. `[desc]`

### FR5: OverdueChecker class

- **FR5.1** A scheduled background thread marks late tasks (FR2.2) as Overdue. It runs once when the app starts and then every minute. It never changes Done tasks. `[desc]`
- **FR5.2** If one check fails, for example because the database is away for a moment, the error is written to the app's log and the next check still runs. `[assumption]`

### FR6: ActivityLog class

- **FR6.1** It puts events in a `BlockingQueue`, and one background worker saves them to PostgreSQL. The events are: task added, edited, done, reopened, deleted, and overdue. `[desc]` `[assumption]`
- **FR6.2** If one event cannot be saved, the error is written to the app's log and the worker carries on with the next event. Events still waiting when the app is stopped normally are saved first. `[assumption]`

### FR7: Summary page

- **FR7.1** Totals: `GET /api/summary` returns the totals for open, done and overdue tasks, and the number of tasks for each priority. `[desc]`
- **FR7.2** Recent activity: `GET /api/activity` returns the 10 latest events, newest first. `[change 2]` `[assumption]`
- **FR7.3** The Summary page shows the totals and the tasks by priority from `/api/summary`, and the recent activity from `/api/activity`. `[desc]` `[change 2]`

### FR8: Run it on your Mac

Docker on your Mac is the only place the app is deployed. `[change 1]`

- **FR8.1** A Docker Compose file starts the app and PostgreSQL with one command. Tasks are still there after a stop and a start. `[desc]` `[change 1]`
- **FR8.2** PostgreSQL uses port 5434 on your Mac. Nothing in this project uses ports 5433 or 6379, or names, starts, stops or changes a decentcare container. `[desc]`

### FR9: One app container

- **FR9.1** One Docker container holds the Spring Boot app with the finished React pages inside it, so the pages and the API share one web address. `[desc]`

### FR10: A board like Jira's

- **FR10.1** The Tasks page is a board with one column for each status, in the order Open, Overdue, Done. Each column shows its number of tasks, and each task is a card. `[change 3]`
- **FR10.2** Dragging a card to Done completes the task, and dragging it out of Done opens it again. Dragging between Open and Overdue changes nothing, because of FR2.3. Every card also has a tick box, so it works without dragging. `[change 3]`
- **FR10.3** Creating and editing a task open in a window on top of the page. Create works on both pages. `[change 3]`
- **FR10.4** While you work on the code, the React pages can run on port 3000, and they use the Java app on port 8080. The Docker app keeps its own copy of the pages (FR9.1). `[change 4]`

## Non-Functional Requirements

- **NFR1** Memory: the app container uses less than 512 MB in total, counting everything Java needs and not only its heap. Check: run it with a 512 MB limit in Docker, use both pages, and see it stay below the limit without being stopped. `[desc]`
- **NFR2** Settings and passwords: the app listens on the `PORT` variable and builds the JDBC URL from separate host, port, database, user and password variables. Passwords are kept in a `.env` file that Git ignores, never in the code or in the Docker image. A `.env.example` file shows the names without real values. `[desc]` `[change 2]`
- **NFR3** Safety: every value reaches the database as a query parameter, and user text never becomes part of an SQL command. Error answers never show internal details such as stack traces. `[desc]` `[change 2]` `[assumption]`
- **NFR4** Unit tests: TaskSummary, OverdueChecker and ActivityLog each have unit tests that run without a database or Docker. `[desc]` `[assumption]`
- **NFR5** Database tests: the native query and the JdbcTemplate query are tested against a real PostgreSQL, with Testcontainers. `[change 2]`
- **NFR6** Database styles: each API uses the style in this table. A short comment in each place says which style it is and when to use it. `[change 2]`

  | API | Database style |
  |-----|----------------|
  | GET, POST, PUT and DELETE for `/api/tasks` | Spring Data JPA with Hibernate |
  | `GET /api/tasks/overdue` | A native SQL query inside the JPA repository |
  | `GET /api/activity` | Plain SQL with JdbcTemplate, without JPA |
  | `GET /api/summary` | Tasks are loaded with JPA and counted with Java streams in TaskSummary |

- **NFR7** Layers: the backend uses Controller, Service and Repository layers. The API takes in and returns DTOs, which are small classes made only for that, and never a JPA entity. `[change 2]`
- **NFR8** Errors: one global exception handler answers every error with a clear message and the right HTTP status. `[change 2]`
- **NFR9** Tables: only Flyway creates and changes tables. Hibernate never does. `[change 2]`
- **NFR10** Formatter and linter: Java and React each have both, and all code passes them. ESLint checks the component rules (NFR11) where it can. `[change 2]`
- **NFR11** React components: they are small arrow functions with PascalCase names, and all API calls are in a separate folder. New components are checked against these rules, and you are told about anything that does not follow them. `[change 2]`
- **NFR12** README: a short `README.md` explains how to run and test the app. `[change 2]`

## Constraints

- The frontend is React with Vite. Node.js is used only to build the pages, never to run the backend. `[desc]`
- The backend is Java 25, Spring Boot and Maven. The database is PostgreSQL. `[desc]`
- No cloud: no Render, no AWS and no other cloud, and no `render.yaml` file. `[desc]` `[change 1]` `[change 2]`
- No Git remote and no deployment until you say yes. You are asked before each Git commit, and nothing is pushed. `[desc]` `[change 2]`
- You see each code plan and approve it before it is built, and each step is explained in simple words. `[desc]`

## Assumptions

Please correct any of these that are wrong.

- **"Today" means today in India** (`Asia/Kolkata`), because your Mac is set to that time zone. Docker containers normally use another one (UTC), so this is a setting you can change.
- **Only your Mac can open the app.** There is no login, so other devices on your Wi-Fi cannot reach the app or the database.
- **Past due dates are allowed.** Such a task is Overdue right away.
- **Filters** are by status and by priority. There is no text search.
- **No page uses `/api/tasks/overdue`.** The Tasks page filters the tasks it already has. You can open this address in your browser to see its answer.
- **"Tasks by priority"** counts all tasks, including the Done ones.
- **Recent activity** shows the 10 latest events.
- **Activity events are also saved with JdbcTemplate**, because they have no JPA entity.
- **The 512 MB limit** is for the app container. PostgreSQL runs beside it in its own container.
- **The app opens on port 8080** on your Mac, which was free when I checked.
- **The limits** for the title (200 characters) and the due date (2000 to 2100) are my choice.
- **The React pages are written in JavaScript**, not in TypeScript, so there is one language less to learn.

## Limits You Should Know About

- **You create the `.env` file once, before the first start.** You copy `.env.example` and choose a password. After that, one command starts the app.
- **Late tasks are marked only while the app is running.** If the app is stopped or your Mac sleeps, the check at the start (FR5.1) or the next check catches up.
- **Your tasks live in a Docker volume**, which is a storage folder that Docker looks after. They stay when you stop, start or rebuild the app. The command `docker compose down -v` deletes them for good.
- **The database tests need Docker to be running.** Testcontainers starts its own PostgreSQL on a free port and removes it after the tests. The unit tests do not need Docker.
- **JPA needs more memory than plain SQL.** The app is measured against the 512 MB limit (NFR1) after it is built.

## Out of Scope

- Render, AWS and any other cloud `[change 1]`
- Login, user accounts and sharing
- Redis
- Reminders, emails and notifications
- Tags, sub-tasks, attachments and text search
- Backups of the database

## Open Questions

None.
