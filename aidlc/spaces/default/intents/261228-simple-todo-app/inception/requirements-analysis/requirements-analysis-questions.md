# Requirements Analysis: Questions

These are the only things your request leaves open that would change what gets
built. Everything else is taken from your request or written down as an
assumption in `requirements.md` for you to check.

## Q1. [Product] Is a due date just a day, or a day and a time?

The app looks for late tasks every minute, so it needs to know the exact moment
a task becomes late.

A. Just a day: a task due on 10 January turns Overdue when 11 January starts
B. A day and a time: a task due on 10 January at 3:00 pm turns Overdue within a minute after 3:00 pm
X. Other (please specify)

[Answer]: A

## Q2. [Product] If you mark a task Done by mistake, can you undo it?

This decides whether the Tasks page needs a way to open a finished task again.

A. Yes: un-tick it, and it goes back to Open, or to Overdue if its due date has passed
B. No: Done is final, and the only thing left to do is delete the task
X. Other (please specify)

[Answer]: A

## Q3. [Operations] What should happen to your tasks when Render's free database runs out?

A free Render database stops working 30 days after you create it. Render deletes
it 14 days later, with everything in it, and free databases have no backups
(source: https://render.com/docs/free). This is only about the copy on Render.
The database on your Mac has no such limit.

A. Losing them is fine, this is for learning: I make a new, empty database each time
B. I want to keep them: add a small script and a short guide that save a copy to my Mac and load it into a new database
C. I will pay for a database before the 30 days are over, so nothing is lost
X. Other (please specify)

[Answer]: A

**Note:** this question no longer applies. When you reviewed the requirements you
wrote: "No cloud for now. Do not use Render or any other cloud, and do not create
render.yaml. The only deployment target is Docker on my Mac, using Docker
Compose. Keep everything else the same."
