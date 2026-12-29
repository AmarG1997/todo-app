# Unit Test Instructions

A unit test is a small check of one class or one page. These tests need no
database, no Docker and no running app. Run every command from the project
folder, `todo-app`.

## Test tools

| Part | Tools | Where they are set up |
|------|-------|-----------------------|
| Java | JUnit and MockMvc, both part of `spring-boot-starter-webmvc-test` | `backend/pom.xml` |
| React | Vitest 4.1, jsdom 27.4 (a simulated browser), Testing Library 16.3 | `frontend/package.json` and `frontend/vite.config.js` |

## Run the tests

Download the packages for the pages. This is needed once, and again after
`frontend/package-lock.json` changes:

```bash
npm --prefix frontend ci
```

Run the Java tests:

```bash
mvn -f backend/pom.xml test -Dtest='TaskTest,TaskSummaryTest,OverdueCheckerTest,ActivityLogTest,TaskValidatorTest,TaskServiceTest,TaskApiTest'
```

Run the React tests:

```bash
npm --prefix frontend test -- src/filterTasks.test.js src/pages/TasksPage.test.jsx src/pages/SummaryPage.test.jsx
```

A run is good when the Java command ends with `BUILD SUCCESS` and the React
command shows no failed test.

## What each test file checks

| Test file | What it checks | Requirements |
|-----------|----------------|--------------|
| `TaskTest` | Due yesterday is Overdue; due today or tomorrow is Open | FR2.1, FR2.2 |
| `TaskSummaryTest` | Counts by status and priority; an empty list gives zeros | FR4.1 |
| `OverdueCheckerTest` | Marks only late Open tasks, by the date in India; never touches Done tasks; goes on after a failed check | FR5.1, FR5.2 |
| `ActivityLogTest` | One worker saves events in order; goes on after a failed save; saves waiting events when it is closed | FR6.1, FR6.2 |
| `TaskValidatorTest` | Good input is accepted and trimmed; every wrong field is named; values at the edge of each limit | FR3.1, FR3.2, FR3.3 |
| `TaskServiceTest` | Add, edit, tick, un-tick and delete; the status that results; the event that is logged | FR1.2, FR1.3, FR1.4, FR1.5, FR2.3 |
| `TaskApiTest` | The right answer codes; 400 names the wrong field; 404 for an unknown id; the summary; no technical details in errors | FR1.1, FR1.5, FR3.4, FR7.1, NFR3 |
| `filterTasks.test.js` | One filter, both filters together, and no filter | FR1.6 |
| `TasksPage.test.jsx` | Shows the tasks; a tick sends Done; shows the server's message | FR1.1, FR1.4, FR3.4 |
| `SummaryPage.test.jsx` | Shows the totals and the recent activity | FR7.1 |

Checked in the Build and Test stage instead, because they need Docker or the
real PostgreSQL: the SQL commands (Step 5), FR8.1, FR8.2, FR9.1, NFR1 and NFR2.

## Expected coverage

This plan sets no percentage. The goal is that every requirement in the table
has at least one test that fails when the requirement is broken.

## Stand-ins used by the tests

- **No mocking library.** Simple stand-ins are easier to read.
- **Database:** `InMemoryTaskRepository` keeps the tasks in a list.
- **Saving events:** the test gives `ActivityLog` a list to write to, or a method that fails on purpose.
- **Clock:** `Clock.fixed(...)` in the time zone `Asia/Kolkata`. One test uses a moment when India already has the next day but UTC does not.
- **Threads:** a test waits for a signal from the thread (`CountDownLatch`, or `close()` on the class), with a time limit. It never waits with `Thread.sleep`, because such tests fail at random.
- **Pages:** the functions in `api.js` are replaced, so no request leaves the test.

## Test data

Each test creates the few tasks it needs, with names that say why they are
there, for example "Late and open". Tests share no data and can run in any
order.
