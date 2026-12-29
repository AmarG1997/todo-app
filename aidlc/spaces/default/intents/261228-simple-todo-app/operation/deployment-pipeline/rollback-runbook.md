# Going Back to the Old Version

Run every command from the `todo-app` folder.

## When to go back

- A container is not "Up" in `docker compose ps`.
- A page does not open, or `/api/summary` answers with an error.
- Your tasks are missing or wrong.

Look at the log first with `docker compose logs app`. It often names the reason.

## A. The tables did not change

```bash
docker tag todo-app:previous todo-app
docker compose up --detach --no-build
```

Your tasks stay as they are.

## B. The tables changed

This puts back the copy from before the update. **Everything you changed in the
app after the copy is lost.** The third command deletes the current database, so
first check with `ls -lh backups` that the copy is there and is not 0 bytes.

```bash
docker compose stop app
docker tag todo-app:previous todo-app
docker compose exec -T database sh -c 'dropdb --username="$POSTGRES_USER" "$POSTGRES_DB" && createdb --username="$POSTGRES_USER" "$POSTGRES_DB"'
docker compose exec -T database sh -c 'pg_restore --exit-on-error --username="$POSTGRES_USER" --dbname="$POSTGRES_DB"' < backups/before-update.dump
docker compose up --detach --no-build
```

If the fourth command fails, do not start the app. The copy is still in
`backups`, so you can run the third and fourth commands again.

## After going back

1. Do the checks in step 5 of `cd-config.md`.
2. Your code is still the new version. Fix the problem before you use `--build` again, or the same version comes back.

## The first version

There is nothing older to go back to. `docker compose down` stops the app and
keeps your tasks.

Never use `docker compose down -v` to go back. It deletes all your tasks for good.

## What was tested

| Part | Result |
|------|--------|
| Copy and restore of the database | Tried on 29 December 2026 on a throwaway PostgreSQL 18: the task came back, and the newer table and column were gone |
| Going back to the old app image | Tried on 29 December 2026 with the real app and an empty task list: the old image was running again after about 4 seconds |
