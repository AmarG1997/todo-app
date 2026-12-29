# Dashboards

There is no separate dashboard program. Two commands show the whole picture.
Run them in the project folder.

| Question | Command | Good |
|----------|---------|------|
| Is the app healthy? | `docker compose ps` | Both containers say "healthy" |
| How much memory is used? | `docker stats --no-stream todo-app-app-1 todo-app-database-1` | App under 350 MiB of 384; database under 115 MiB of 128 |

`log-queries.md` has the commands for errors, speed and number of requests.

## Measured on 29 December 2026, just after the restart

| What | Value |
|------|-------|
| Health | Both containers healthy |
| Memory | App 215 MiB, database 25 MiB |
| 102 test requests | All worked, all took less than half a second |
