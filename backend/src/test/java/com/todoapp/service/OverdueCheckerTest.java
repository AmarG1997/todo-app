package com.todoapp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Checks how late tasks are marked. */
class OverdueCheckerTest {

    // At this moment it is already 11 January in India, but still 10 January in UTC.
    private static final Instant JUST_AFTER_MIDNIGHT = Instant.parse("2027-01-10T18:31:00Z");
    private static final Clock CLOCK = Clock.fixed(JUST_AFTER_MIDNIGHT, ZoneId.of("Asia/Kolkata"));
    private static final LocalDate TODAY_IN_INDIA = LocalDate.of(2027, 1, 11);

    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final ActivityLog activityLog = mock(ActivityLog.class);
    private final PlatformTransactionManager database = mock(PlatformTransactionManager.class);
    private final OverdueChecker overdueChecker =
            new OverdueChecker(
                    taskRepository, activityLog, new TransactionTemplate(database), CLOCK);

    @Test
    void marksLateOpenTaskByTheDateInIndia() {
        Task lateTask = lateTask();
        whenLateOpenTasksAre(lateTask);
        when(taskRepository.markOverdue(7L, TODAY_IN_INDIA)).thenReturn(1);

        overdueChecker.checkTasks();

        InOrder order = inOrder(taskRepository, database, activityLog);
        order.verify(taskRepository).markOverdue(7L, TODAY_IN_INDIA);
        order.verify(database).commit(any());
        order.verify(activityLog).add(EventType.OVERDUE, "Late and open");
    }

    @Test
    void writesNoEventWhenYouChangeTheTaskAtTheSameMoment() {
        Task lateTask = lateTask();
        whenLateOpenTasksAre(lateTask);
        when(taskRepository.markOverdue(7L, TODAY_IN_INDIA)).thenReturn(0);

        overdueChecker.checkTasks();

        verify(taskRepository).markOverdue(7L, TODAY_IN_INDIA);
        verifyNoInteractions(activityLog);
    }

    @Test
    void goesOnAfterAFailedCheck() {
        Task lateTask = lateTask();
        when(taskRepository.findByStatusAndDueDateBefore(any(), any()))
                .thenThrow(new DataAccessResourceFailureException("away"))
                .thenReturn(List.of(lateTask));
        when(taskRepository.markOverdue(7L, TODAY_IN_INDIA)).thenReturn(1);

        overdueChecker.checkTasks();
        verifyNoInteractions(activityLog);

        overdueChecker.checkTasks();
        verify(activityLog).add(EventType.OVERDUE, "Late and open");
    }

    @Test
    void runsAtTheStartAndThenEveryMinute() throws NoSuchMethodException {
        Scheduled timer =
                OverdueChecker.class.getMethod("checkTasks").getAnnotation(Scheduled.class);

        assertThat(timer.fixedRate()).isEqualTo(1);
        assertThat(timer.timeUnit()).isEqualTo(TimeUnit.MINUTES);
        assertThat(timer.initialDelay()).isNotPositive();
    }

    private void whenLateOpenTasksAre(Task task) {
        when(taskRepository.findByStatusAndDueDateBefore(Status.OPEN, TODAY_IN_INDIA))
                .thenReturn(List.of(task));
    }

    private static Task lateTask() {
        Task task = new Task("Late and open", LocalDate.of(2027, 1, 10), Priority.LOW, Status.OPEN);
        ReflectionTestUtils.setField(task, "id", 7L);
        return task;
    }
}
