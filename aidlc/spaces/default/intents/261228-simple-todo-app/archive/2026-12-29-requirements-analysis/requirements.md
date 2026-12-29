# Requirements: Simple To-Do App

This is the list of what the app must do. Each line can be checked with a clear
yes or no.

The tag at the end of a line says where it comes from:

- `[desc]`: your request
- `[Q1]`, `[Q2]`: your answer to that question
- `[change]`: the change you asked for when you reviewed this list: "No cloud for now. Do not use Render or any other cloud, and do not create render.yaml. The only deployment target is Docker on my Mac, using Docker Compose. Keep everything else the same."
- `[assumption]`: something I filled in, listed again under Assumptions so you can correct it

## Intent Analysis

You want a small to-do app for one person. It should show what is open, what is
done and what is late, without you having to work that out yourself. It runs on
your Mac in Docker, and nowhere else for now. You are also learning, so the code
should stay small and easy to read.

The app is a success when:

- one command starts it on your Mac
- you can add, edit, complete, delete and filter tasks in the browser
- late tasks are marked Overdue without you doing anything
- the pages and the API run together in one app container

## Functional Requirements

### FR1: Work with tasks

The Tasks page does all of this through the REST API.

- **FR1.1** See tasks: `GET /api/tasks` returns every task with its id, title, due date, priority and status. `[desc]`
- **FR1.2** Add a task: `POST /api/tasks` with a title, due date and priority saves the task and answers 201. A new task is Open, or Overdue if its due date has already passed. `[desc]` `[assumption]`
- **FR1.3** Edit a task: `PUT /api/tasks/{id}` changes the title, due date and priority. `[desc]`
- **FR1.4** Complete a task: ticking a task makes it Done. Un-ticking it makes it Open again, or Overdue if its due date has passed. This also uses `PUT /api/tasks/{id}`. `[desc]` `[Q2]`
- **FR1.5** Delete a task: `DELETE /api/tasks/{id}` removes it and answers 204. `[desc]`
- **FR1.6** Filter tasks: the Tasks page can show only one status, only one priority, or both together. `[desc]` `[assumption]`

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

- **FR7.1** `GET /api/summary` returns the totals for open, done and overdue tasks, the number of tasks for each priority, and the 10 latest events, newest first. The Summary page shows all of it. `[desc]` `[assumption]`

### FR8: Run it on your Mac

Docker on your Mac is the only place the app is deployed. `[change]`

- **FR8.1** A Docker Compose file starts the app and PostgreSQL with one command. Tasks are still there after a stop and a start. `[desc]` `[change]`
- **FR8.2** PostgreSQL uses port 5434 on your Mac. Nothing in this project uses ports 5433 or 6379, or names, starts, stops or changes a decentcare container. `[desc]`

### FR9: One app container

- **FR9.1** One Docker container holds the Spring Boot app with the finished React pages inside it, so the pages and the API share one web address. `[desc]`

## Non-Functional Requirements

- **NFR1** Memory: the app container uses less than 512 MB in total, counting everything Java needs and not only its heap. Check: run it with a 512 MB limit in Docker, use both pages, and see it stay below the limit without being stopped. `[desc]`
- **NFR2** Settings: the app listens on the `PORT` variable and builds the JDBC URL from separate host, port, database, user and password variables. No password is written in the code or in the Docker image. `[desc]`
- **NFR3** Safety: user text never becomes part of an SQL command, and error answers never show internal details such as stack traces. `[desc]` `[assumption]`
- **NFR4** Tests: TaskSummary, OverdueChecker and ActivityLog each have unit tests, and the tests run without a database or Docker. `[desc]` `[assumption]`

## Constraints

- The frontend is React with Vite. Node.js is used only to build the pages, never to run the backend. `[desc]`
- The backend is Java 25, Spring Boot and Maven. The database is PostgreSQL. `[desc]`
- No cloud: no Render, no AWS and no other cloud, and no `render.yaml` file. `[desc]` `[change]`
- No Git remote, push or deployment until you say yes. `[desc]`
- You see each code plan and approve it before it is built, and each step is explained in simple words. `[desc]`

## Assumptions

Please correct any of these that are wrong.

- **"Today" means today in India** (`Asia/Kolkata`), because your Mac is set to that time zone. Docker containers normally use another one (UTC), so this is a setting you can change.
- **Only your Mac can open the app.** There is no login, so other devices on your Wi-Fi cannot reach the app or the database.
- **Past due dates are allowed.** Such a task is Overdue right away.
- **Filters** are by status and by priority. There is no text search.
- **"Tasks by priority"** counts all tasks, including the Done ones.
- **Recent activity** shows the 10 latest events.
- **The 512 MB limit** is for the app container. PostgreSQL runs beside it in its own container.
- **The app opens on port 8080** on your Mac, which was free when I checked.
- **The limits** for the title (200 characters) and the due date (2000 to 2100) are my choice.

## Limits You Should Know About

- **Late tasks are marked only while the app is running.** If the app is stopped or your Mac sleeps, the check at the start (FR5.1) or the next check catches up.
- **Your tasks live in a Docker volume**, which is a storage folder that Docker looks after. They stay when you stop, start or rebuild the app. The command `docker compose down -v` deletes them for good.

## Out of Scope

- Render, AWS and any other cloud `[change]`
- Login, user accounts and sharing
- Redis
- Reminders, emails and notifications
- Tags, sub-tasks, attachments and text search
- Backups of the database

## Open Questions

None.
