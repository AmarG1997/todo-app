# Observability Setup: Questions

"Observability" means being able to see if the app is healthy, and why not when
it is not. For one person on one Mac, a few commands are enough. There is no
cloud, no extra monitoring program and no tracing across several services,
because there is only one service.

## Q1. [Operations] Should Docker check by itself that the app is healthy?

Docker already does this for the database. For the app it only knows that the
program is running, not that it answers.

A. Yes: Docker asks the app every 30 seconds, and `docker compose ps` then shows "healthy" or "unhealthy". This adds a few lines to `compose.yaml`.
B. No: I check it myself with a command
X. Other (please specify)

[Answer]: A

## Q2. [Operations] How much of the app's log should be kept?

The log is where errors are written. Docker has no size limit for it now, so it
can slowly fill the disk.

A. Up to 30 MB for each container; the oldest lines are removed first. This adds a few lines to `compose.yaml`.
B. No limit
X. Other (please specify)

[Answer]: A

## Q3. [Product] When is the app "good enough"?

This is the goal the health checks are compared with. It counts only the time
while the app is switched on.

A. Over 30 days, at least 99% of requests work, and 95% of them take less than half a second
B. No goal: I just look at it when something feels wrong
X. Other (please specify)

[Answer]: A
