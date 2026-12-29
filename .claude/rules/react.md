---
paths:
  - "frontend/src/**/*.{js,jsx,css}"
---

# React rules

These add detail to the main rules in `aidlc/spaces/default/memory/project.md`.

## Components

- Write every component as an arrow function, one in each file. The file has the same name: `const TaskRow = ({ task }) => { ... }` is in `TaskRow.jsx`.
- Keep a component under 100 lines. Move a big or repeated part into its own component.
- Pages are in `src/pages/`, all other components in `src/components/`.
- Names: `onDelete` for a prop, `handleDelete` for the function behind it, `isLoading` for a yes-or-no value.

## Data from the server

- Every API call is a function in `src/api/`. A component never calls `fetch` itself.
- Show a loading, an empty and an error state. Never hide an error: show the server's message.

## Input and security

- Check the input in the form to help the user. The server always checks it again.
- Let React show all text. Never use `dangerouslySetInnerHTML`.
- Never put a password or key in the page code, because everyone who opens the app can read it.
- Give every input a label, and use a real `<button>` for every action.

## Tests

- Test what the user sees and clicks, with Vitest and Testing Library.
- Test the normal, the loading, the empty and the error state.

## After creating a component

Check it against these rules, and tell me about anything that does not follow them.
