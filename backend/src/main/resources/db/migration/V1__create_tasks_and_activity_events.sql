-- Creates the two tables of the app: the tasks, and what happened to them.
-- The CHECK rules are a second safety net behind the checks in the Java code.

CREATE TABLE tasks (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(200) NOT NULL CHECK (title <> ''),
    due_date DATE NOT NULL,
    priority VARCHAR(10) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    status VARCHAR(10) NOT NULL CHECK (status IN ('OPEN', 'DONE', 'OVERDUE'))
);

-- An event keeps a copy of the title, so it still makes sense after its task is deleted.
CREATE TABLE activity_events (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type VARCHAR(10) NOT NULL
        CHECK (type IN ('ADDED', 'EDITED', 'DONE', 'REOPENED', 'DELETED', 'OVERDUE')),
    task_title VARCHAR(200) NOT NULL,
    happened_at TIMESTAMPTZ NOT NULL
);
