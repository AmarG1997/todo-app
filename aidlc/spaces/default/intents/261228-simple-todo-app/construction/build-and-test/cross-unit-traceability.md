# Requirement Coverage

Verdict: **pass**. 41 of 41 requirements are covered. Not covered: none.

This work has no separate units, so everything was built in Code Generation.

| Requirement | Covered | File | Checked by |
|---|---|---|---|
| FR1.1 | Yes | `backend/src/test/java/com/todoapp/controller/TaskControllerTest.java` | Automatic test |
| FR1.2 | Yes | `backend/src/test/java/com/todoapp/service/TaskServiceTest.java` | Automatic test |
| FR1.3 | Yes | `backend/src/test/java/com/todoapp/service/TaskServiceTest.java` | Automatic test |
| FR1.4 | Yes | `frontend/src/components/TaskCard.test.jsx` | Automatic test |
| FR1.5 | Yes | `backend/src/test/java/com/todoapp/controller/TaskControllerTest.java` | Automatic test |
| FR1.6 | Yes | `frontend/src/utils/filterTasks.test.js` | Automatic test |
| FR1.7 | Yes | `backend/src/test/java/com/todoapp/repository/TaskRepositoryIT.java` | Automatic test |
| FR2.1 | Yes | `backend/src/main/resources/db/migration/V1__create_tasks_and_activity_events.sql` | Tests, linter or code review |
| FR2.2 | Yes | `backend/src/test/java/com/todoapp/model/StatusTest.java` | Automatic test |
| FR2.3 | Yes | `backend/src/test/java/com/todoapp/service/TaskServiceTest.java` | Automatic test |
| FR3.1 | Yes | `backend/src/test/java/com/todoapp/dto/TaskRequestTest.java` | Automatic test |
| FR3.2 | Yes | `backend/src/test/java/com/todoapp/controller/TaskControllerTest.java` | Automatic test |
| FR3.3 | Yes | `backend/src/test/java/com/todoapp/controller/TaskControllerTest.java` | Automatic test |
| FR3.4 | Yes | `backend/src/test/java/com/todoapp/controller/TaskControllerTest.java` | Automatic test |
| FR4.1 | Yes | `backend/src/test/java/com/todoapp/service/TaskSummaryTest.java` | Automatic test |
| FR5.1 | Yes | `backend/src/test/java/com/todoapp/service/OverdueCheckerTest.java` | Automatic test |
| FR5.2 | Yes | `backend/src/test/java/com/todoapp/service/OverdueCheckerTest.java` | Automatic test |
| FR6.1 | Yes | `backend/src/test/java/com/todoapp/service/ActivityLogTest.java` | Automatic test |
| FR6.2 | Yes | `backend/src/test/java/com/todoapp/service/ActivityLogTest.java` | Automatic test |
| FR7.1 | Yes | `backend/src/test/java/com/todoapp/controller/SummaryControllerTest.java` | Automatic test |
| FR7.2 | Yes | `backend/src/test/java/com/todoapp/repository/ActivityRepositoryIT.java` | Automatic test |
| FR7.3 | Yes | `frontend/src/pages/SummaryPage.test.jsx` | Automatic test |
| FR8.1 | Yes | `compose.yaml` | Running app |
| FR8.2 | Yes | `compose.yaml` | Running app |
| FR9.1 | Yes | `Dockerfile` | Running app |
| FR10.1 | Yes | `frontend/src/pages/TasksPage.test.jsx` | Automatic test |
| FR10.2 | Yes | `frontend/src/pages/TasksPage.test.jsx` | Automatic test, and Chrome |
| FR10.3 | Yes | `frontend/src/components/App.test.jsx` | Automatic test, and Chrome |
| FR10.4 | Yes | `frontend/vite.config.js` | Running app |
| NFR1 | Yes | `compose.yaml` | Running app |
| NFR2 | Yes | `backend/src/main/resources/application.yml` | Running app |
| NFR3 | Yes | `backend/src/test/java/com/todoapp/repository/ActivityRepositoryIT.java` | Automatic test |
| NFR4 | Yes | `backend/src/test/java/com/todoapp/service/ActivityLogTest.java` | Automatic test |
| NFR5 | Yes | `backend/src/test/java/com/todoapp/repository/TaskRepositoryIT.java` | Automatic test |
| NFR6 | Yes | `backend/src/main/java/com/todoapp/repository/TaskRepository.java` | Tests, linter or code review |
| NFR7 | Yes | `backend/src/main/java/com/todoapp/service/TaskService.java` | Tests, linter or code review |
| NFR8 | Yes | `backend/src/main/java/com/todoapp/exception/GlobalExceptionHandler.java` | Tests, linter or code review |
| NFR9 | Yes | `backend/src/test/java/com/todoapp/repository/TaskRepositoryIT.java` | Automatic test |
| NFR10 | Yes | `backend/pom.xml` | Tests, linter or code review |
| NFR11 | Yes | `frontend/eslint.config.js` | Tests, linter or code review |
| NFR12 | Yes | `README.md` | Tests, linter or code review |

The page tests run in jsdom, a simulated browser. The main actions on both pages were also checked in Chrome; see `test-results.md`.
