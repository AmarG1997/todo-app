package com.todoapp.repository;

import com.todoapp.model.ActivityEvent;
import com.todoapp.model.EventType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Reads and writes the activity events.
 *
 * <p>Style: plain SQL with JdbcTemplate, without JPA. Use it for a list or a report that needs no
 * entity.
 */
@Repository
public class ActivityRepository {

    private final JdbcTemplate jdbcTemplate;

    public ActivityRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Style: JdbcTemplate. Use it to add a simple row; each ? is filled in safely. */
    public void save(ActivityEvent event) {
        jdbcTemplate.update(
                """
                INSERT INTO activity_events (type, task_title, happened_at)
                VALUES (?, ?, ?)
                """,
                event.type().name(),
                event.taskTitle(),
                event.happenedAt().atOffset(ZoneOffset.UTC));
    }

    /** Style: JdbcTemplate. Use it to read a short list that needs no entity. */
    public List<ActivityEvent> findLatestEvents(int limit) {
        return jdbcTemplate.query(
                """
                SELECT
                    type,
                    task_title,
                    happened_at
                FROM activity_events
                ORDER BY happened_at DESC, id DESC
                LIMIT ?
                """,
                ActivityRepository::readEvent,
                limit);
    }

    private static ActivityEvent readEvent(ResultSet row, int rowNumber) throws SQLException {
        return new ActivityEvent(
                EventType.valueOf(row.getString("type")),
                row.getString("task_title"),
                row.getObject("happened_at", OffsetDateTime.class).toInstant());
    }
}
