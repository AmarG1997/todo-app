package com.todoapp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.todoapp.dto.TaskRequest;
import com.todoapp.dto.TaskResponse;
import com.todoapp.exception.TaskNotFoundException;
import com.todoapp.model.EventType;
import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Checks how tasks are added, changed and deleted, and which event is logged. */
class TaskServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);
    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2027-01-10T08:00:00Z"), ZoneId.of("Asia/Kolkata"));

    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final ActivityLog activityLog = mock(ActivityLog.class);
    private final PlatformTransactionManager database = mock(PlatformTransactionManager.class);
    private final TaskService taskService =
            new TaskService(taskRepository, activityLog, new TransactionTemplate(database), CLOCK);

    @BeforeEach
    void saveReturnsTheSameTask() {
        when(taskRepository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void listsAllTasks() {
        when(taskRepository.findAllByOrderByDueDateAscIdAsc())
                .thenReturn(List.of(new Task("Buy milk", TODAY, Priority.LOW, Status.OPEN)));

        assertThat(taskService.findAllTasks())
                .containsExactly(
                        new TaskResponse(null, "Buy milk", TODAY, Priority.LOW, Status.OPEN));
    }

    @Test
    void listsLateTasksByTodaysDate() {
        when(taskRepository.findOverdueTasks(TODAY))
                .thenReturn(List.of(new Task("Late", YESTERDAY, Priority.LOW, Status.OVERDUE)));

        assertThat(taskService.findOverdueTasks())
                .extracting(TaskResponse::title)
                .containsExactly("Late");
    }

    @Test
    void addsOpenTaskEvenWhenAnotherStatusIsSent() {
        TaskResponse task = taskService.addTask(request("Buy milk", TODAY, Status.DONE));

        assertThat(task.status()).isEqualTo(Status.OPEN);
        verify(activityLog).add(EventType.ADDED, "Buy milk");
    }

    @Test
    void addsOverdueTaskWhenItsDueDateHasPassed() {
        TaskResponse task = taskService.addTask(request("Late", YESTERDAY, null));

        assertThat(task.status()).isEqualTo(Status.OVERDUE);
    }

    @Test
    void logsTheEventOnlyAfterTheChangeIsInTheDatabase() {
        taskService.addTask(request("Buy milk", TODAY, null));

        InOrder order = inOrder(taskRepository, database, activityLog);
        order.verify(taskRepository).save(any());
        order.verify(database).commit(any());
        order.verify(activityLog).add(EventType.ADDED, "Buy milk");
    }

    @Test
    void logsNoEventWhenTheChangeCannotBeSaved() {
        doThrow(new DataAccessResourceFailureException("away")).when(database).commit(any());

        assertThatThrownBy(() -> taskService.addTask(request("Buy milk", TODAY, null)))
                .isInstanceOf(DataAccessResourceFailureException.class);
        verifyNoInteractions(activityLog);
    }

    @Test
    void editKeepsTheTickWhenNoStatusIsSent() {
        savedTask("Buy milk", YESTERDAY, Status.DONE);

        TaskResponse task = taskService.changeTask(7, request("Buy bread", YESTERDAY, null));

        assertThat(task.title()).isEqualTo("Buy bread");
        assertThat(task.status()).isEqualTo(Status.DONE);
        verify(activityLog).add(EventType.EDITED, "Buy bread");
    }

    @Test
    void movingTheDueDateOfAnOverdueTaskToTodayOpensItAgain() {
        savedTask("Late", YESTERDAY, Status.OVERDUE);

        TaskResponse task = taskService.changeTask(7, request("Late", TODAY, Status.OVERDUE));

        assertThat(task.status()).isEqualTo(Status.OPEN);
        verify(activityLog).add(EventType.EDITED, "Late");
    }

    @Test
    void tickingATaskMakesItDone() {
        savedTask("Late", YESTERDAY, Status.OVERDUE);

        TaskResponse task = taskService.changeTask(7, request("Late", YESTERDAY, Status.DONE));

        assertThat(task.status()).isEqualTo(Status.DONE);
        verify(activityLog).add(EventType.DONE, "Late");
    }

    @Test
    void untickingALateTaskMakesItOverdue() {
        savedTask("Late", YESTERDAY, Status.DONE);

        TaskResponse task = taskService.changeTask(7, request("Late", YESTERDAY, Status.OPEN));

        assertThat(task.status()).isEqualTo(Status.OVERDUE);
        verify(activityLog).add(EventType.REOPENED, "Late");
    }

    @Test
    void logsBothEventsWhenAnEditMakesAnOpenTaskLate() {
        savedTask("Buy milk", TODAY, Status.OPEN);

        taskService.changeTask(7, request("Buy milk", YESTERDAY, null));

        InOrder order = inOrder(activityLog);
        order.verify(activityLog).add(EventType.EDITED, "Buy milk");
        order.verify(activityLog).add(EventType.OVERDUE, "Buy milk");
    }

    @Test
    void savingWithoutAChangeLogsNoEvent() {
        savedTask("Buy milk", TODAY, Status.OPEN);

        taskService.changeTask(7, request("Buy milk", TODAY, Status.OPEN));

        verifyNoInteractions(activityLog);
    }

    @Test
    void deletesATask() {
        Task task = savedTask("Buy milk", TODAY, Status.OPEN);

        taskService.deleteTask(7);

        verify(taskRepository).delete(task);
        verify(activityLog).add(EventType.DELETED, "Buy milk");
    }

    @Test
    void refusesToChangeOrDeleteAnUnknownTask() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.changeTask(99, request("Buy milk", TODAY, null)))
                .isInstanceOf(TaskNotFoundException.class);
        assertThatThrownBy(() -> taskService.deleteTask(99))
                .isInstanceOf(TaskNotFoundException.class);
        verifyNoInteractions(activityLog);
    }

    private Task savedTask(String title, LocalDate dueDate, Status status) {
        Task task = new Task(title, dueDate, Priority.MEDIUM, status);
        when(taskRepository.findById(7L)).thenReturn(Optional.of(task));
        return task;
    }

    private static TaskRequest request(String title, LocalDate dueDate, Status status) {
        return new TaskRequest(title, dueDate, Priority.MEDIUM, status);
    }
}
