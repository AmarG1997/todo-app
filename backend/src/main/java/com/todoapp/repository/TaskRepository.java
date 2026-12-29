package com.todoapp.repository;

import com.todoapp.model.Status;
import com.todoapp.model.Task;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Reads and writes tasks.
 *
 * <p>Style: Spring Data JPA with Hibernate, which writes the SQL for {@code findById}, {@code save}
 * and {@code delete}. Use it to read and save whole objects, such as one task.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Style: JPA, with the query taken from the method name. Use it for a simple sorted list. */
    List<Task> findAllByOrderByDueDateAscIdAsc();

    /** Style: JPA, with the query taken from the method name. Use it for one or two conditions. */
    List<Task> findByStatusAndDueDateBefore(Status status, LocalDate today);

    /**
     * Style: native SQL. Use it when the result is still tasks, but you want to write the SQL
     * yourself.
     */
    @Query(
            nativeQuery = true,
            value =
                    """
                    SELECT
                        id,
                        title,
                        due_date,
                        priority,
                        status
                    FROM tasks
                    WHERE status <> 'DONE'
                        AND due_date < :today
                    ORDER BY due_date, id
                    """)
    List<Task> findOverdueTasks(@Param("today") LocalDate today);

    /**
     * Style: JPA with a query written in JPQL. Use it to change rows without loading them first.
     *
     * <p>Call it inside a transaction. The conditions are checked again here, so a task you
     * complete or change at this very moment keeps your change.
     *
     * @return 1 when the task was marked, 0 when it is no longer open and late
     */
    @Modifying
    @Query(
            """
            UPDATE Task task
            SET task.status = com.todoapp.model.Status.OVERDUE
            WHERE task.id = :id
                AND task.status = com.todoapp.model.Status.OPEN
                AND task.dueDate < :today
            """)
    int markOverdue(@Param("id") Long id, @Param("today") LocalDate today);
}
