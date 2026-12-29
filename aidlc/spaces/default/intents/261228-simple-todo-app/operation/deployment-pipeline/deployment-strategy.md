# Deployment Strategy

## The choice

**Stop the old version, then start the new one.** Docker Compose does this for
you. The app is away for a few seconds, which is fine for one person.

| Other way | Why not |
|-----------|---------|
| Run the old and the new version side by side, then switch (blue/green) | Needs twice the memory and one more program that switches between them |
| Send a few users to the new version first (canary) | There is only one user |

## Where it runs

| Place | What must be true first | Who decides |
|-------|-------------------------|-------------|
| Docker on this Mac, the only place | All tests, formatters and linters pass | You |

There is no separate test copy of the app and no cloud. Nothing is deployed
when you save or commit code.

## Your choices

- You run written steps yourself (Q1). They are in `cd-config.md`.
- You save a copy of your tasks only before an update that changes the database tables (Q2).
- You start the app yourself. It stays off after your Mac or Docker Desktop restarts (Q3).

## Safety

- **Network:** only this Mac can open ports 8080 and 5434. An update does not change that.
- **Password:** it is only in `.env`. It is not in the image, and the commands never show it.
- **Copy of your tasks:** `backups/before-update.dump` holds the text of your tasks and is not encrypted. Git ignores it. Delete it when you no longer need it.
- **Old image:** `todo-app:previous` stays on this Mac. Nothing is uploaded.
- **Other project:** every command names `todo-app` or uses its `compose.yaml`, so the decentcare containers are not touched.
