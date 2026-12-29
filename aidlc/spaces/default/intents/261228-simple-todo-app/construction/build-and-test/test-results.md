# Test Results

Run on 29 December 2026, on this Mac. Everything passed.

## Build

| Step | Result |
|------|--------|
| Java build with Spotless and Checkstyle | Success |
| Pages: Prettier and ESLint | No problems |
| Docker image | Built, 127 MB |

## Automatic tests

| Kind | Total | Passed | Failed | Skipped |
|------|-------|--------|--------|---------|
| Java unit tests | 83 | 83 | 0 | 0 |
| Database tests on PostgreSQL 18 (Testcontainers) | 15 | 15 | 0 | 0 |
| Page tests, in jsdom (a simulated browser) | 38 | 38 | 0 | 0 |

No coverage percentage was set, so none was measured.

## Checks on the running app

The app and its database ran in Docker with a throwaway password. The person
agreed to this test run first.

| Check | Result |
|-------|--------|
| 27 API checks: normal answers, 400, 404, and SQL text in a title | All passed |
| Tasks page in Chrome: add, tick, edit, delete, filter by status | Works |
| Summary page in Chrome: totals, priorities, recent activity | Works |
| Late task marked Overdue by the background check | Within a minute, with its event |
| Stop and start | All tasks kept; 20 of 20 events from just before the stop were saved |
| `PORT=8099` | The app listens on 8099 |
| Database away | 500 "Something went wrong", without details; works again when the database is back |
| This Mac's Wi-Fi address | Does not open the app |
| Memory of the app container | Highest 221 MiB (its limit is 384 MiB); never stopped for memory |
| Password in the app's log or the image history | Not found |

In Chrome, a script answered the "Delete?" question, because an open question
box blocks the test tool.

Afterwards the test containers, their network and the test data were removed.
The image `todo-app` is still there. The decentcare containers kept running.

## Not tried

- The settings came from the shell, not from a real `.env` file, because that file is the person's to create.
- The memory was measured during a few minutes of use, not over days.
