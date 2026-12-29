# Smoke Test Results

A smoke test is a short check right after the start: does the app work at all?
Run on 29 December 2026. Everything passed.

| Check | Result |
|-------|--------|
| `/` and `/summary` | Answer with 200 |
| `/api/tasks`, `/api/tasks/overdue`, `/api/activity` and `/api/summary` | Answer with 200 |
| Tasks page in Chrome | Opens and shows "No tasks yet" |
| Summary page in Chrome | Opens and shows every total as 0 |

No test task was added, so your list starts empty. Adding, editing, ticking and
deleting were tested earlier today on the same code; see `test-results.md` of
Build and Test.

## Second version: the board like Jira's

First tried on a throwaway copy with its own database, so your data was not touched.

| Check in Chrome | Result |
|-----------------|--------|
| Drag a card from Open to Done, from Overdue to Done, and from Done back to Overdue | Works |
| Create a task and edit it; close the window with Escape | Works |
| Summary page with tiles, bars and labels | Works |
| Both pages at phone width (390 pixels) | Fit without sideways scrolling |
| <http://localhost:3000> with your real data | The board opens, and the Create window opens and closes |
