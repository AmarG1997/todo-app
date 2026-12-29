package com.todoapp.service;

import com.todoapp.dto.TaskRequest;
import com.todoapp.dto.TaskResponse;
import com.todoapp.exception.TaskNotFoundException;
import com.todoapp.model.EventType;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Lists, adds, changes and deletes tasks, and gives each task the right status.
 *
 * <p>It uses a TransactionTemplate, because an event may only be logged after the transaction has
 * ended and the change is really in the database.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ActivityLog activityLog;
    private final TransactionTemplate transaction;
    private final Clock clock;

    public TaskService(
            TaskRepository taskRepository,
            ActivityLog activityLog,
            TransactionTemplate transaction,
            Clock clock) {
        this.taskRepository = taskRepository;
        this.activityLog = activityLog;
        this.transaction = transaction;
        this.clock = clock;
    }

    public List<TaskResponse> findAllTasks() {
        return toResponses(taskRepository.findAllByOrderByDueDateAscIdAsc());
    }

    public List<TaskResponse> findOverdueTasks() {
        return toResponses(taskRepository.findOverdueTasks(LocalDate.now(clock)));
    }

    public TaskResponse addTask(TaskRequest request) {
        Status status = Status.OPEN.forDueDate(request.dueDate(), LocalDate.now(clock));
        Task newTask = new Task(request.title(), request.dueDate(), request.priority(), status);
        Task savedTask = transaction.execute(ignored -> taskRepository.save(newTask));
        activityLog.add(EventType.ADDED, savedTask.getTitle());
        return TaskResponse.from(savedTask);
    }

    public TaskResponse changeTask(long id, TaskRequest request) {
        TaskChange change = transaction.execute(ignored -> applyChange(findTask(id), request));
        change.eventTypes().forEach(type -> activityLog.add(type, change.task().getTitle()));
        return TaskResponse.from(change.task());
    }

    public void deleteTask(long id) {
        Task deletedTask =
                transaction.execute(ignored -> {
                    Task task = findTask(id);
                    taskRepository.delete(task);
                    return task;
                });
        activityLog.add(EventType.DELETED, deletedTask.getTitle());
    }

    private Task findTask(long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    private TaskChange applyChange(Task task, TaskRequest request) {
        TaskResponse before = TaskResponse.from(task);
        Status wantedStatus = Optional.ofNullable(request.status()).orElse(before.status());
        Status newStatus = wantedStatus.forDueDate(request.dueDate(), LocalDate.now(clock));
        task.change(request.title(), request.dueDate(), request.priority(), newStatus);
        return new TaskChange(taskRepository.save(task), findEventTypes(before, task));
    }

    private static List<EventType> findEventTypes(TaskResponse before, Task task) {
        return Stream.of(findUserEvent(before, task), findOverdueEvent(before, task))
                .flatMap(Optional::stream)
                .toList();
    }

    /** Ticking counts more than editing. Without any difference there is no event. */
    private static Optional<EventType> findUserEvent(TaskResponse before, Task task) {
        boolean wasDone = before.status() == Status.DONE;
        boolean isDone = task.getStatus() == Status.DONE;
        if (wasDone != isDone) {
            return Optional.of(isDone ? EventType.DONE : EventType.REOPENED);
        }
        return isEdited(before, task) ? Optional.of(EventType.EDITED) : Optional.empty();
    }

    /** OverdueChecker only looks at Open tasks, so it would miss a task that turns late here. */
    private static Optional<EventType> findOverdueEvent(TaskResponse before, Task task) {
        boolean isNewlyLate = before.status() == Status.OPEN && task.getStatus() == Status.OVERDUE;
        return isNewlyLate ? Optional.of(EventType.OVERDUE) : Optional.empty();
    }

    /** Leaves out the status, because the app can change it to Overdue without you. */
    private static boolean isEdited(TaskResponse before, Task task) {
        return !(before.title().equals(task.getTitle())
                && before.dueDate().equals(task.getDueDate())
                && before.priority() == task.getPriority());
    }

    private static List<TaskResponse> toResponses(List<Task> tasks) {
        return tasks.stream().map(TaskResponse::from).toList();
    }

    /** A changed task, and the events to log for it. */
    private record TaskChange(Task task, List<EventType> eventTypes) {}
}
