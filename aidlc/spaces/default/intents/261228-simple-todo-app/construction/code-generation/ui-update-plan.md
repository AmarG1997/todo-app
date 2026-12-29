# Code Plan: A Board Like Jira's

You asked on 29 December 2026: "i see UI is too simple can you update the UI like JIRA".

Only the pages change. The Java code, the API, the database and your tasks stay
as they are, and no new package is needed. The layout is like Jira's, but it
does not use Jira's name, logo or icons.

## How it will look

```
+-----------------------------------------------------------------+
| To-Do                                              [ + Create ] |
+-----------+-----------------------------------------------------+
| Board     |  Board                                              |
| Summary   |  Status [All]   Priority [All]                      |
|           |                                                     |
|           |  OPEN  2          OVERDUE  1        DONE  1         |
|           |  +-------------+  +-------------+  +-------------+  |
|           |  | Buy milk    |  | Pay the bill|  | Call Mum    |  |
|           |  | 10 Jan 2027 |  | 20 Dec 2026 |  | 5 Jan 2027  |  |
|           |  | HIGH TODO-2 |  | LOW  TODO-3 |  | MED  TODO-1 |  |
|           |  +-------------+  +-------------+  +-------------+  |
+-----------+-----------------------------------------------------+
```

## What changes for you

1. **Frame:** a bar at the top with a Create button, and a menu on the left with Board and Summary.
2. **Board:** one column for each status, with the number of tasks. Each task is a card with its title, due date, a coloured priority label and a short number such as TODO-7.
3. **Move a card:** drag it to Done to finish it, or out of Done to open it again. Each card also keeps its tick box, for the keyboard and for phones.
4. **Overdue stays automatic:** the app decides between Open and Overdue from the due date. Dragging a card between those two columns changes nothing.
5. **Create and edit:** both open in a window on top of the board.
6. **Filters:** status and priority still work as now. Delete still asks first.
7. **Summary page:** the totals become coloured tiles, the priorities become bars, and each event gets a coloured label.
8. **Small screens:** the columns stack under each other.

## Files

| What | Files in `frontend/src/` |
|------|--------------------------|
| New | `components/SideMenu.jsx`, `TaskBoard.jsx`, `BoardColumn.jsx`, `TaskCard.jsx`, `TaskDialog.jsx`, `PriorityBars.jsx` |
| Changed | `App.jsx`, `TaskForm.jsx`, `TaskFilter.jsx`, `CountList.jsx`, `ActivityList.jsx`, both pages, `utils/labels.js`, `styles.css` |
| Removed | `TaskRow.jsx` and `TaskList.jsx`; the card and the board replace them |

`requirements.md` gets your request as change 3, and the README is updated where it no longer fits.

## Tests

The existing tests are moved to the new components, and none is dropped. New tests check:

- a card is in the right column, and each column shows its number
- dropping a card on Done, dropping it out of Done, and dropping it where nothing changes
- a failed move shows the server's message, and the card stays where it was
- Create and edit open, save, and close with Cancel

Then all page tests, Prettier and ESLint run, and I check both pages in Chrome.

## After the build

I put the new version live on this Mac with the steps in `cd-config.md`. The
current version is kept as `todo-app:previous`, so we can go back. The tables do
not change, so your tasks are safe without a copy.
