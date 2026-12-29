package com.todoapp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.todoapp.dto.SummaryResponse;
import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

/** Checks how tasks are counted. */
class TaskSummaryTest {

    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final TaskSummary taskSummary = new TaskSummary(taskRepository);

    @Test
    void countsTasksByStatusAndPriority() {
        when(taskRepository.findAll())
                .thenReturn(
                        List.of(
                                taskWith(Priority.HIGH, Status.OPEN),
                                taskWith(Priority.HIGH, Status.DONE),
                                taskWith(Priority.LOW, Status.OPEN)));

        SummaryResponse summary = taskSummary.countTasks();

        assertThat(summary.byStatus())
                .isEqualTo(Map.of(Status.OPEN, 2L, Status.DONE, 1L, Status.OVERDUE, 0L));
        assertThat(summary.byPriority())
                .isEqualTo(Map.of(Priority.LOW, 1L, Priority.MEDIUM, 0L, Priority.HIGH, 2L));
    }

    @Test
    void showsZeroForEveryGroupWhenThereAreNoTasks() {
        when(taskRepository.findAll()).thenReturn(List.of());

        SummaryResponse summary = taskSummary.countTasks();

        assertThat(summary.byStatus())
                .isEqualTo(Map.of(Status.OPEN, 0L, Status.DONE, 0L, Status.OVERDUE, 0L));
        assertThat(summary.byPriority())
                .isEqualTo(Map.of(Priority.LOW, 0L, Priority.MEDIUM, 0L, Priority.HIGH, 0L));
    }

    @Test
    void passesOnTheErrorWhenTheDatabaseIsAway() {
        when(taskRepository.findAll()).thenThrow(new DataAccessResourceFailureException("away"));

        assertThatThrownBy(taskSummary::countTasks)
                .isInstanceOf(DataAccessResourceFailureException.class);
    }

    private static Task taskWith(Priority priority, Status status) {
        return new Task("Buy milk", LocalDate.of(2027, 1, 10), priority, status);
    }
}
