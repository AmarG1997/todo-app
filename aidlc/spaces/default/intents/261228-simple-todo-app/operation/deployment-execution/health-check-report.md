# Health Check

Measured on 29 December 2026, just after the start.

| Check | Result |
|-------|--------|
| App container | Up, 0 restarts |
| Database container | Up and healthy |
| Memory of the app | 209 MiB of its 384 MiB limit; the requirement is under 512 MB |
| Memory of the database | 30 MiB of its 128 MiB limit |
| Errors and warnings in the app's log | None |

## Check it yourself

| What | Command |
|------|---------|
| Are both containers up? | `docker compose ps` |
| Does the app answer? | `curl --fail http://localhost:8080/api/summary` |
| Are there errors? | `docker compose logs app` |
| How much memory is used? | `docker stats --no-stream todo-app-app-1 todo-app-database-1` |

The memory was measured in the first minute, not over days.

## Second version

| Check | Result |
|-------|--------|
| Containers | App up; database up and healthy |
| Memory of the app | 219 MiB of its 384 MiB limit |
| Errors and warnings in the app's log | None |
