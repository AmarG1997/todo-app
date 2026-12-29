# Unusual Behaviour

There is no automatic detection of unusual behaviour. It needs many requests to
learn what is normal, and one person makes too few. The fixed limits in
`alarms.md` do this job.

| Compare with this normal value | Measured on 29 December 2026 |
|--------------------------------|------------------------------|
| Memory of the app | 210 to 220 MiB |
| Memory of the database | About 25 MiB |
| Start until "healthy" | About 6 seconds |

## What changed in `compose.yaml`

- A health check for the app, a log limit for both containers, and one log line for each request.
- Safety: no new port is open, no password is in the log, and the request lines contain no task titles.
- Going back: remove the `healthcheck` of the app, the `logging` lines and the `SERVER_TOMCAT_ACCESSLOG` lines, then run `docker compose up --detach`.
