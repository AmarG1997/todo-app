# Project-Level Rules

> Project-specific specialisation and corrections. Loaded after `org.md` and
> `team.md` as strict-additive guidance.
> Populated by practices-discovery and the self-learning loop.
>
> Use sparingly: most teams don't need a project layer. Reach for it
> only when this specific project needs stable, durable guidance beyond the
> team practice (for example, package-specific release checks or an additional
> regression suite for a legacy component).

## Way of Working

- Show me each code plan and wait for my approval before you build it.
- Explain each step in simple words. I am a beginner.
- Ask me before each Git commit. Never push.

## Walking Skeleton

<!-- Project-specific specialisation. Example: -->
<!-- The walking skeleton must exercise the legacy service adapter as well -->
<!-- as the new service boundary. -->

## Testing Posture

- Every class with logic has unit tests. They run without a database and without Docker.
- Test the normal case and at least two wrong or unusual cases.
- Test the native query and the JdbcTemplate query against a real PostgreSQL, with Testcontainers.
- Never skip or weaken a test to make it pass.

## Guard Policy

<!-- Project-specific. Mode: strict, relaxed, or off. Strict here holds for every intent, whatever one person asks in chat; relaxed or off here applies to every intent whose policy came from its scope, unless the person sets another; changing this line changes it. A section under the retired Change Control heading, written by an earlier release, is still read. -->

## Deployment

- The app runs only on this Mac, with Docker Compose. Ask me before you deploy it.
- Do not use AWS or any other cloud.
- PostgreSQL uses port 5434. Ports 5433 and 6379 and the decentcare containers belong to another project. Never touch them.

## Code Style

All code:

- One job for each class and method. Keep them small.
- Full, clear names: `findOverdueTasks`, not `getOT`.
- No unused code and no copied code.
- Start each class with one line that says what it is for. Other comments say why, not what.
- Run the formatter and the linter before you show me code: Spotless and Checkstyle for Java, Prettier and ESLint for React.

React:

- Write React components as arrow functions.
- Use PascalCase names for components.
- Keep components small.
- Keep API calls in a separate folder, `frontend/src/api/`.
- ESLint checks these rules where it can.

## Tech Stack

- Backend: Java 25, Spring Boot and Maven. No Node.js backend.
- Database: PostgreSQL.
- Frontend: React with Vite, in JavaScript.

## Decided

Each API reaches the database in its own way, so that I can learn every style (decided 2026-12-29):

| API | Database style |
|-----|----------------|
| GET, POST, PUT and DELETE for `/api/tasks` | Spring Data JPA with Hibernate |
| `GET /api/tasks/overdue` | A native SQL query inside the JPA repository |
| `GET /api/activity` | Plain SQL with JdbcTemplate, without JPA. The Summary page gets recent activity from here. |
| `GET /api/summary` | Load tasks with JPA and count them with Java streams in `TaskSummary` |

## Scope Overrides

<!-- Custom scope rules for this project. -->

## Forbidden

- NEVER join user input into SQL text. Pass every value as a query parameter.
- NEVER put a password or key in code, logs or Git.
- NEVER show stack traces or other internal details to the user.
- NEVER hide an error. Handle it, log it or pass it on.

## Mandated

- ALWAYS use Controller, Service and Repository layers.
- ALWAYS use DTOs for API input and output. Never return a JPA entity.
- ALWAYS check every input on the server, because there is no login.
- ALWAYS answer errors through the one global exception handler, with a clear message and the right HTTP status.
- ALWAYS change the database with a new Flyway file. Hibernate never creates or changes tables.
- ALWAYS add a short comment to each query that says which database style it is and when to use it.
- ALWAYS keep passwords in the `.env` file, which Git ignores. `.env.example` shows the names without real values.
- ALWAYS keep the short `README.md` up to date. It explains how to run and test the app.

## Corrections

<!-- Project-specific corrections from human feedback. -->
<!-- Format: NEVER/ALWAYS [behavior] (learned [date]) -->
