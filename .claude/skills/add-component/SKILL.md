---
name: add-component
description: Adds a new React component as an arrow function, with loading, empty and error states and a test. Use it when the user asks for a new component, page or form.
argument-hint: "[component name and what it shows]"
---

# Add a React component

What to add: $ARGUMENTS

If nothing is named above, ask what the component should show.

First read `aidlc/spaces/default/memory/project.md` and `.claude/rules/react.md`. Then look at a component that already exists and build the new one the same way.

## 1. Plan it

Say in simple words what the component shows, which data it needs and where it is used. Show the plan and wait for approval. Write no code before that.

## 2. Create the file

- Put it in `frontend/src/components/`, or in `frontend/src/pages/` if it is a whole page.
- Use a PascalCase name for the component and the file, such as `TaskCount` in `TaskCount.jsx`.
- Write it as an arrow function:

  ```jsx
  const TaskCount = ({ count }) => <p>{count} tasks</p>;

  export default TaskCount;
  ```

- Get data from the server through a function in `frontend/src/api/`. Never call `fetch` in a component.

## 3. Handle every state

- **Loading**: show that the data is on its way.
- **Empty**: say that there is nothing yet, and what the user can do.
- **Error**: show a clear message. Use the server's message if there is one.

A component that only shows what it is given has no loading or error state of its own. Say so instead of adding code that never runs.

## 4. Add a test

Create `TaskCount.test.jsx` next to the component. Test what the user sees in the normal, loading, empty and error state.

## 5. Check it against the rules

1. Run the formatter, ESLint and the tests. The commands are in `README.md`.
2. Go through `.claude/rules/react.md` line by line. Tell the user about anything that does not follow the rules, even something small. If everything fits, say that.
3. Say in simple words what the new files do. Ask before you make a Git commit. Never push.
