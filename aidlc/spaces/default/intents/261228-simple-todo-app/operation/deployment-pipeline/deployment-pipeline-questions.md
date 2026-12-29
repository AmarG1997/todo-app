# Deployment Pipeline: Questions

"Deploying" here means putting a new version of the app into Docker on your
Mac. Most choices are already made: there is one place to run it, you approve
every deployment, and there is no cloud. These are the only open ones.

## Q1. [Operations] How do you want to put a new version of the app live?

The steps are the same either way: run the tests, keep the old version, start
the new one, and check that it works.

A. A written list of commands that you run yourself, one by one, so you see what each one does
B. A small script that runs all the steps with one command and stops at the first problem. You see its code plan first.
X. Other (please specify)

[Answer]: A

## Q2. [Operations] Should an update save a copy of your tasks first?

Going back to an older version of the app is easy, but a new version may also
have changed the database, and that cannot be undone without a copy. You left
regular backups out of the requirements. This is only about one copy just
before an update.

A. Yes, before every update: one extra command that saves a file on your Mac, which Git ignores
B. Only before an update that changes the database tables
C. No: losing the tasks is fine, this is for learning
X. Other (please specify)

[Answer]: B

## Q3. [Operations] Should the app start again by itself?

Now it stays off after your Mac or Docker Desktop restarts, until you start it.

A. No, I start it myself when I need it. Nothing changes.
B. Yes, it starts together with Docker Desktop, unless I stopped it myself. This adds one line for the app and one for the database in `compose.yaml`.
X. Other (please specify)

[Answer]: A
