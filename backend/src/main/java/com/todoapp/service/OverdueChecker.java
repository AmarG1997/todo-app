package com.todoapp.service;

import com.todoapp.model.EventType;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** Marks late tasks as Overdue in the background, at the start and then every minute. */
@Service
public class OverdueChecker {

    private static final Logger log = LoggerFactory.getLogger(OverdueChecker.class);

    private final TaskRepository taskRepository;
    private final ActivityLog activityLog;
    private final TransactionTemplate transaction;
    private final Clock clock;

    public OverdueChecker(
            TaskRepository taskRepository,
            ActivityLog activityLog,
            TransactionTemplate transaction,
            Clock clock) {
        this.taskRepository = taskRepository;
        this.activityLog = activityLog;
        this.transaction = transaction;
        this.clock = clock;
    }

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void checkTasks() {
        try {
            markLateTasks(LocalDate.now(clock));
        } catch (RuntimeException exception) {
            log.error("The check for late tasks failed. It runs again in a minute.", exception);
        }
    }

    private void markLateTasks(LocalDate today) {
        taskRepository
                .findByStatusAndDueDateBefore(Status.OPEN, today)
                .forEach(task -> markLateTask(task, today));
    }

    private void markLateTask(Task task, LocalDate today) {
        int markedTasks =
                transaction.execute(ignored -> taskRepository.markOverdue(task.getId(), today));
        // Not marked means that you completed, changed or deleted the task at this very moment.
        if (markedTasks == 1) {
            activityLog.add(EventType.OVERDUE, task.getTitle());
        }
    }
}
