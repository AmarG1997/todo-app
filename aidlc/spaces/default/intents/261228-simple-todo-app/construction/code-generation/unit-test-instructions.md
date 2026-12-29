# Unit Test Instructions

There are two kinds of tests:

- **Unit tests** are small checks of one class or one page. They need no database, no Docker and no running app.
- **Database tests** check the SQL on a real PostgreSQL. Testcontainers starts a temporary one in Docker and removes it afterwards, so Docker must be running.

Run every command from the project folder, `todo-app`.

## Test tools

| Part | Tools | Where they are set up |
|------|-------|-----------------------|
| Java unit tests | JUnit, Mockito and MockMvc, all part of Spring Boot's test packages | `backend/pom.xml` |
| Database tests | Testcontainers with `postgres:18-alpine` | `backend/pom.xml` and `PostgresTestConfig.java` |
| React tests | Vitest 4.1, jsdom 27.4 (a simulated browser), Testing Library 16.3 with user-event 14.6 | `frontend/package.json` and `frontend/vite.config.js` |

## Run the tests

Download the packages for the pages. This is needed once, and again after
`frontend/package-lock.json` changes:

```bash
npm --prefix frontend ci
```

Run the Java unit tests, without Docker:

```bash
mvn -f backend/pom.xml test -Dtest='StatusTest,TaskRequestTest,TaskSummaryTest,OverdueCheckerTest,ActivityLogTest,TaskServiceTest,ActivityServiceTest,TaskControllerTest,SummaryControllerTest,ActivityControllerTest'
```

Run the database tests. Docker must be running. This command runs the unit tests
first, and it also checks the format and the style of the Java code:

```bash
mvn -f backend/pom.xml verify -Dit.test='TaskRepositoryIT,ActivityRepositoryIT'
```

Run the React tests:

```bash
npm --prefix frontend test -- src/utils/filterTasks.test.js src/api/request.test.js src/components/TaskForm.test.jsx src/components/TaskCard.test.jsx src/components/App.test.jsx src/utils/moveTask.test.js src/pages/TasksPage.test.jsx src/pages/SummaryPage.test.jsx
```

A run is good when the Java commands end with `BUILD SUCCESS` and the React
command shows no failed test.

## Check the format and the style

```bash
npm --prefix frontend run format:check
```

```bash
npm --prefix frontend run lint
```

To let the tools fix the format, run `mvn -f backend/pom.xml spotless:apply` for
Java and `npm --prefix frontend run format` for React.

## What each test file checks

| Test file | What it checks | Requirements |
|-----------|----------------|--------------|
| `StatusTest` | Due yesterday is Overdue; due today or tomorrow is Open; Done stays Done | FR2.2, FR2.3 |
| `TaskRequestTest` | Good input is accepted and trimmed; wrong titles, dates and missing values are refused; values at the edge of each limit | FR3.1, FR3.2, FR3.3 |
| `TaskSummaryTest` | Counts by status and priority; an empty list gives zeros | FR4.1, FR7.1 |
| `OverdueCheckerTest` | Marks only late Open tasks, by the date in India; writes no event when you changed the task at the same moment; goes on after a failed check | FR5.1, FR5.2 |
| `ActivityLogTest` | One worker saves events in order; goes on after a failed save; saves waiting events when it stops; leaves an event out when the queue is full | FR6.1, FR6.2 |
| `TaskServiceTest` | Add, edit, tick, un-tick and delete; the status that results; the event that is logged; an unknown id | FR1.2, FR1.3, FR1.4, FR1.5, FR1.7, FR2.3 |
| `ActivityServiceTest` | Asks for the 10 latest events; an empty list stays empty | FR7.2 |
| `TaskControllerTest` | The right answer codes; 400 names the wrong field; 404 for an unknown id; no technical details in errors | FR1.1, FR1.2, FR1.3, FR1.5, FR1.7, FR3.2, FR3.3, FR3.4, NFR3, NFR8 |
| `SummaryControllerTest` | The totals; no technical details when something breaks | FR7.1, NFR3, NFR8 |
| `ActivityControllerTest` | The events; an empty list | FR7.2 |
| `TaskRepositoryIT` | The tables fit the Java classes; the native query finds only late tasks, the earliest first; marking a task Overdue leaves Done tasks alone | FR1.1, FR1.7, FR2.1, NFR5, NFR9 |
| `ActivityRepositoryIT` | The 10 latest events, newest first; an empty table; a title that looks like an SQL command is saved as plain text | FR7.2, NFR3, NFR5 |
| `filterTasks.test.js` | One filter, both filters together, no filter, nothing found | FR1.6 |
| `request.test.js` | Returns the data; passes on the server's message; says so when the app cannot be reached | FR3.4 |
| `TaskForm.test.jsx` | Sends the right values; shows what is wrong; fills in the values when you edit | FR1.2, FR1.3, FR3.4 |
| `TaskCard.test.jsx` | A tick moves the task to Done, un-ticking moves it to Open; Delete asks first | FR1.4, FR1.5 |
| `moveTask.test.js` | Which status a move sends, and when it changes nothing | FR2.3, FR10.2 |
| `App.test.jsx` | The Create window: a new task appears, a failed one keeps the window open, Cancel adds nothing | FR1.2, FR10.3 |
| `TasksPage.test.jsx` | Normal, loading, empty and error state; the filter; the columns; dragging a card; the edit window | FR1.1, FR1.6, FR3.4, FR10.1, FR10.2, FR10.3 |
| `SummaryPage.test.jsx` | Normal, loading, empty and error state | FR7.3 |

Checked in the Build and Test stage instead, because they need the finished
container: FR8.1, FR8.2, FR9.1, NFR1 and NFR2.

Checked by the formatters, the linters and the code review instead of a test:
NFR4, NFR6, NFR7, NFR10, NFR11 and NFR12.

## Expected coverage

This plan sets no percentage. The goal is that every requirement in the table
has at least one test that fails when the requirement is broken, and that every
class with logic is tested for the normal case and for at least two wrong or
unusual cases.

## Stand-ins used by the tests

- **Database in unit tests:** Mockito creates a stand-in for `TaskRepository` and `ActivityRepository`. The test says what it answers, or lets it fail on purpose.
- **Database in database tests:** no stand-in. The temporary PostgreSQL gets its tables from the same Flyway file as the real one.
- **Clock:** `Clock.fixed(...)` in the time zone `Asia/Kolkata`. One test uses a moment when India already has the next day but UTC does not.
- **Threads:** a test waits for a signal from the thread (`CountDownLatch`, or stopping the class), with a time limit. It never waits with `Thread.sleep`, because such tests fail at random.
- **Pages:** the functions in `src/api/` are replaced, so no request leaves the test.

## Test data

Each test creates the few tasks it needs, with names that say why they are
there, for example "Late and open". Tests share no data and can run in any
order. Each database test is undone after it has run.
