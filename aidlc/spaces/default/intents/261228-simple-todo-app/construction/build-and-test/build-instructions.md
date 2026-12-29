# Build Instructions

Run every command from the project folder, `todo-app`.

## What you need

- Docker Desktop, running
- For the tests outside Docker: Java 25, Maven 3.9 and Node.js 20.19 or newer

## Settings

Copy `.env.example` to `.env` once and type a password after `DB_PASSWORD=`.
Git ignores `.env`. The Java and page tests do not need it.

## Build

| What | Command |
|------|---------|
| Download the page packages | `npm --prefix frontend ci` |
| Check and test the Java code | `mvn -f backend/pom.xml verify` |
| Build the Docker image, with the pages inside | `docker compose build` |

## Check the build

- The Java command ends with `BUILD SUCCESS`.
- `docker image ls todo-app` shows the image.
- After `docker compose up --detach`, <http://localhost:8080> shows the Tasks page within about 10 seconds.

## When something goes wrong

| Problem | What to do |
|---------|------------|
| "Put DB_PASSWORD in the .env file" | Create `.env` and choose a password |
| Port 8080 is taken | Set `APP_PORT` in `.env` |
| Port 5434 is taken | Find the other program first. Do not switch to 5433; it belongs to another project. |
| The password is refused after you changed `.env` | PostgreSQL keeps the password from its first start. Put the old one back. |
| The database tests cannot start | Start Docker Desktop |
