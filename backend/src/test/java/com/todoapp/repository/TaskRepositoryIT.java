package com.todoapp.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

/** Checks the task queries on a real PostgreSQL, with the tables that Flyway creates. */
@DataJpaTest
@Import(PostgresTestConfig.class)
class TaskRepositoryIT {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);

    @Autowired private TaskRepository taskRepository;
    @Autowired private TestEntityManager entityManager;

    @Test
    void savesAndReadsTasksWithTheEarliestDueDateFirst() {
        saveTask("Later", TODAY.plusDays(1), Status.OPEN);
        saveTask("Sooner", TODAY, Status.DONE);
        entityManager.clear();

        assertThat(taskRepository.findAllByOrderByDueDateAscIdAsc())
                .extracting(Task::getTitle, Task::getPriority, Task::getStatus)
                .containsExactly(
                        tuple("Sooner", Priority.HIGH, Status.DONE),
                        tuple("Later", Priority.HIGH, Status.OPEN));
    }

    @Test
    void findsOnlyLateTasksWithTheEarliestFirst() {
        saveTask("Late and open", YESTERDAY, Status.OPEN);
        saveTask("Very late and overdue", TODAY.minusDays(5), Status.OVERDUE);
        saveTask("Late but done", YESTERDAY, Status.DONE);
        saveTask("Due today", TODAY, Status.OPEN);

        assertThat(taskRepository.findOverdueTasks(TODAY))
                .extracting(Task::getTitle)
                .containsExactly("Very late and overdue", "Late and open");
    }

    @Test
    void findsOpenTasksWithAnEarlierDueDate() {
        saveTask("Late and open", YESTERDAY, Status.OPEN);
        saveTask("Late and already marked", YESTERDAY, Status.OVERDUE);
        saveTask("Due today", TODAY, Status.OPEN);

        assertThat(taskRepository.findByStatusAndDueDateBefore(Status.OPEN, TODAY))
                .extracting(Task::getTitle)
                .containsExactly("Late and open");
    }

    @Test
    void marksLateOpenTaskAsOverdue() {
        Task task = saveTask("Late and open", YESTERDAY, Status.OPEN);

        assertThat(taskRepository.markOverdue(task.getId(), TODAY)).isEqualTo(1);
        assertThat(readStatusAgain(task)).isEqualTo(Status.OVERDUE);
    }

    @Test
    void doesNotMarkDoneTaskOrTaskDueToday() {
        Task doneTask = saveTask("Late but done", YESTERDAY, Status.DONE);
        Task taskDueToday = saveTask("Due today", TODAY, Status.OPEN);

        assertThat(taskRepository.markOverdue(doneTask.getId(), TODAY)).isZero();
        assertThat(taskRepository.markOverdue(taskDueToday.getId(), TODAY)).isZero();
        assertThat(readStatusAgain(doneTask)).isEqualTo(Status.DONE);
        assertThat(readStatusAgain(taskDueToday)).isEqualTo(Status.OPEN);
    }

    @Test
    void databaseRefusesTitleThatIsTooLong() {
        assertThatThrownBy(() -> saveTask("x".repeat(201), TODAY, Status.OPEN))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Task saveTask(String title, LocalDate dueDate, Status status) {
        return taskRepository.saveAndFlush(new Task(title, dueDate, Priority.HIGH, status));
    }

    private Status readStatusAgain(Task task) {
        entityManager.clear();
        return taskRepository.findById(task.getId()).orElseThrow().getStatus();
    }
}
