# Deployment Log

First start of the app on this Mac, on 29 December 2026 at 12:02 (India time).

| Step | Result |
|------|--------|
| Approval | You wrote "approve, start the app on my mac" |
| Tests | 98 Java and 38 page tests passed; formatters and linters found nothing |
| `.env` file | You created it. The password was not shown, and Git ignores the file. Its permissions were changed so that only your Mac user can read it. |
| Build and start | `docker compose up --build --detach` |
| Database tables | Flyway created them (version 1) |
| Ready | About 4 seconds after the containers started |
| Test of going back | A pretend new version was started, then the old one was put back. Both worked. The pretend image was removed. |

## What is running

| Container | Address, only on this Mac |
|-----------|---------------------------|
| `todo-app-app-1` | <http://localhost:8080> |
| `todo-app-database-1` | Port 5434 |

The first app image was `9f37f56c2241`. The second one, now running, is `a57fda77fee6`. The decentcare containers were not touched and
are still running.

## Stop and start

- `docker compose down` stops the app and keeps your tasks.
- `docker compose up --detach` starts it again.

## Second version: the board like Jira's

On 29 December 2026, after you approved the plan in `ui-update-plan.md`.

| Step | Result |
|------|--------|
| Tests | 98 Java and 51 page tests passed; formatters and linters found nothing |
| Old version | Kept as `todo-app:previous` |
| Copy of the tasks | Not needed, because the tables did not change |
| Start | Ready after about 4 seconds; your task was still there |
| React on port 3000 | Started with `npm --prefix frontend run dev`, as you asked. It is a helper for working on the code, not part of the Docker app. |
