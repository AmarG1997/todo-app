# Build and Test Summary

The app builds, all 136 automatic tests pass, and it works in Docker on this Mac.

## Tests

The test strategy is Minimal, so there are no extra instruction files. The tests
are described in `../code-generation/unit-test-instructions.md`, and all results
are in `test-results.md`.

## Target Verification Matrix

| Target ID | Source | Expected | Actual | Evidence | Owning Stage | Verdict |
|-----------|--------|----------|--------|----------|--------------|---------|
| NFR1 | `requirements.md` | App container under 512 MB | Highest 221 MiB | `test-results.md` | build-and-test | Met |
| FR8.1 | `requirements.md` | One command starts both; tasks stay | Ready in 4 s; all tasks kept | `test-results.md` | build-and-test | Met |
| FR8.2 | `requirements.md` | PostgreSQL on 5434; decentcare untouched | On 127.0.0.1:5434; decentcare still running | `test-results.md` | build-and-test | Met |
| FR9.1 | `requirements.md` | Pages and API in one container | Both on port 8080 | `test-results.md` | build-and-test | Met |
| NFR2 | `requirements.md` | `PORT` and database settings from variables; no password in the image | Works; no password found | `test-results.md` | build-and-test | Met |
| Testing Contract | `code-generation-plan.md` | Every requirement tested; all tests pass | 136 of 136 pass | `test-results.md` | build-and-test | Met |

## Readiness

- Build: ready
- Tests: ready
- Deployment on this Mac: ready, once the person has created `.env`

## Known limits

- A tick can undo an edit made in another tab less than a minute earlier. A full fix needs a new database column.
- While the database is away, a page can wait up to about 30 seconds before it shows the error.
