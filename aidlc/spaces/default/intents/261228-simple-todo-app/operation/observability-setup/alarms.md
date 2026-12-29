# Alarms

No message is sent to you. Docker shows a problem, and you look when something
feels wrong. Docker does not restart an unhealthy app by itself.

## Health check

Docker asks `/api/summary` in the app every 30 seconds. An answer that is an
error or takes more than 5 seconds counts as a failure. Three failures in a row
mean "unhealthy". This address needs the database, so a broken database shows up too.

The check was tried on a throwaway copy, with a shorter time between the checks.
With the database stopped, the copy became "unhealthy". It became "healthy" again
after the database came back.

## When to act

| Sign | How serious | What to do |
|------|-------------|------------|
| The app is "unhealthy" or does not open | High | Read the errors: `docker compose logs app`. Then restart it: `docker compose restart app` |
| The database is "unhealthy" | High | `docker compose logs database`, then `docker compose restart database` |
| It began right after an update | High | Go back to the old version: `../deployment-pipeline/rollback-runbook.md` |
| Fewer than 99.5% of requests work, or fewer than 97% are fast | Medium | Look for the cause before the goal in `slo-config.md` is missed |
| Memory of the app is over 350 MiB | Medium | Restart the app; if it comes back, the limit in `compose.yaml` is too low |

You are the only contact: you own and run the app. Never use
`docker compose down -v` to repair something, because it deletes all tasks.
