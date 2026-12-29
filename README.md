# To-Do App

A small to-do app for one person. It runs only on this Mac, in Docker.

- **Pages:** React with Vite, in `frontend/`
- **API:** Java 25 with Spring Boot, in `backend/`
- **Database:** PostgreSQL 18

## Run the app

You need Docker Desktop.

1. Once, before the first start, create your settings file. Then open `.env` and
   type a password after `DB_PASSWORD=`.

   ```bash
   cp .env.example .env
   ```

2. Start the app and its database. The first time takes a few minutes.

   ```bash
   docker compose up --build --detach
   ```

3. Open <http://localhost:8080>.

| What you want | Command |
|---------------|---------|
| Stop the app; your tasks stay | `docker compose down` |
| See if the app is healthy | `docker compose ps` shows "healthy" or "unhealthy" |
| See the app's log | `docker compose logs app` |
| See only the errors | `docker compose logs app \| grep ERROR` |
| Use another port | Set `APP_PORT` in `.env` and start again |

`docker compose down -v` also deletes all your tasks for good.

## Update the app

After the code has changed and the tests pass:

1. Keep the version that works now, so you can go back to it.

   ```bash
   docker tag todo-app todo-app:previous
   ```

2. If there is a new file in `backend/src/main/resources/db/migration/`, the
   database tables change. Save a copy of your tasks while the app is running.

   ```bash
   mkdir -p backups
   docker compose exec -T database sh -c 'pg_dump --format=custom --username="$POSTGRES_USER" "$POSTGRES_DB"' > backups/before-update.dump
   ```

3. Build and start the new version, then open both pages to check it.

   ```bash
   docker compose up --build --detach
   ```

If something is wrong, [go back to the old version](aidlc/spaces/default/intents/261228-simple-todo-app/operation/deployment-pipeline/rollback-runbook.md).

## Test the app

Run every command from this folder. You need Java 25, Maven and Node.js 20.19 or
newer. Download the page packages once:

```bash
npm --prefix frontend ci
```

| What it checks | Command |
|----------------|---------|
| Java unit tests, without Docker | `mvn -f backend/pom.xml test` |
| Everything in Java: unit tests, database tests, format and style. Docker must be running. | `mvn -f backend/pom.xml verify` |
| The pages | `npm --prefix frontend test` |
| Format of the pages | `npm --prefix frontend run format:check` |
| Style of the pages | `npm --prefix frontend run lint` |

To fix the format, run `mvn -f backend/pom.xml spotless:apply` or
`npm --prefix frontend run format`.

## Change the pages while the app runs

Start the app as above. Java then runs on port 8080. Start the React pages on
port 3000 in a second terminal window, and stop them there with Ctrl+C:

```bash
npm --prefix frontend run dev
```

Open <http://localhost:3000>. The pages change as soon as you save a file, and
they show the same tasks. <http://localhost:8080> shows a change only after the
steps in "Update the app".

If you set another `APP_PORT`, change the port in `frontend/vite.config.js` too.

## The API

| Address | What it does | Database style |
|---------|--------------|----------------|
| `GET`, `POST /api/tasks` | List and add tasks | JPA with Hibernate |
| `PUT`, `DELETE /api/tasks/{id}` | Change and delete a task | JPA with Hibernate |
| `GET /api/tasks/overdue` | List late tasks | Native SQL |
| `GET /api/activity` | The 10 latest events | JdbcTemplate |
| `GET /api/summary` | Totals by status and priority | JPA and Java streams |
