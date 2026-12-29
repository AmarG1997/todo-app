# Log Commands

Run them in the project folder. For each request the log has one line:

```text
REQUEST GET /api/tasks 200 9987 us
```

This is the kind of request, the address, the status, and the time in
microseconds. 500000 microseconds are half a second. The lines contain no task titles.

## How good is the app?

```bash
docker compose logs app --no-log-prefix | grep '^REQUEST' | grep -v health-check | awk '{n++; if ($4<500) ok++; if ($5<500000) fast++} END {if (n) printf "%d requests, %.1f%% work, %.1f%% under half a second\n", n, 100*ok/n, 100*fast/n; else print "No requests yet"}'
```

## Which errors happened?

```bash
docker compose logs app | grep ERROR
```

## Which requests failed?

```bash
docker compose logs app --no-log-prefix | grep '^REQUEST' | awk '$4>=500'
```

## What happens right now?

This follows the log. Stop it with Ctrl+C.

```bash
docker compose logs app --follow --tail 20
```

## How long the log is kept

At most 30 MB for each container, in 3 files of 10 MB. The oldest lines are
removed first. An update that creates the container again also removes its log.
