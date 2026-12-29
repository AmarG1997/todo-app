# Goal for the App

| What | Goal over the last 30 days |
|------|----------------------------|
| Requests that work | At least 99% |
| Requests that take less than half a second | At least 95% |

- "Works" means that the app did not answer with an error of its own (status 500 or higher). A refused wrong input, such as an empty title, counts as working.
- Only the time while the app is switched on counts. Requests from the health check do not count.
- A request that never reaches the app is not in the log, so it is not counted. The health check shows that case.
- 99% means that 1 of 100 requests may fail. If more fail, repair the app before you add something new.

The command "How good is the app?" in `log-queries.md` shows both numbers.

The log starts again when the container is created again, for example after an
update. The command then covers only the time since that moment, not 30 days.
