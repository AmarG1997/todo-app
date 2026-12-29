# Putting a New Version Live

Run these commands yourself, one by one, from the `todo-app` folder. Go on only
when a step worked. There is no script and no automatic deployment.

## Before the very first start

Create `.env` once: run `cp .env.example .env`, open the file, and type a
password after `DB_PASSWORD=`. Then do steps 1, 4 and 5. There is no older
version yet, so skip steps 2 and 3.

## The steps

### 1. Run the tests

```bash
mvn -f backend/pom.xml verify
npm --prefix frontend ci
npm --prefix frontend test
npm --prefix frontend run format:check
npm --prefix frontend run lint
```

Docker Desktop must be running. If a test fails, stop here. The running app has
not changed.

### 2. Keep the version that works now

```bash
docker tag todo-app todo-app:previous
```

This gives the current app image a second name, so you can go back to it. Do
this only when the current version works. Otherwise you would lose the last good one.

### 3. Only if the database tables change: save a copy of your tasks

The tables change when there is a new file in
`backend/src/main/resources/db/migration/`. The app must be running, because its
database makes the copy.

```bash
mkdir -p backups
docker compose exec -T database sh -c 'pg_dump --format=custom --username="$POSTGRES_USER" "$POSTGRES_DB"' > backups/before-update.dump
ls -lh backups
```

The last command shows the size of the file. If it is 0 bytes, the copy failed,
so do not go on. A new copy replaces the old one. Git ignores the `backups` folder.

### 4. Build and start the new version

```bash
docker compose up --build --detach
```

The app is away for a few seconds. Flyway changes the tables by itself when the
app starts.

### 5. Check that it works

```bash
docker compose ps
curl --fail http://localhost:8080/api/summary
```

- Both containers are "Up", and the second command shows your totals.
- <http://localhost:8080> and <http://localhost:8080/summary> open, and your tasks are there.

If you set `APP_PORT` in `.env`, use that port. If a check fails, follow
`rollback-runbook.md`.

## Settings

| Setting | Where |
|---------|-------|
| Database name, user and password | `.env`, which Git ignores |
| Port and time zone of the app (optional) | `.env` |
| Memory limits and ports | `compose.yaml` |

There are no feature flags, which are switches that turn parts of an app on and
off. A one-person app does not need them.
