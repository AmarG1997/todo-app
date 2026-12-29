package com.todoapp.service;

import com.todoapp.dto.SummaryResponse;
import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Counts the tasks by status and by priority.
 *
 * <p>Style: JPA loads the tasks and Java streams count them. Use it for a short list. For a long
 * list, count in SQL.
 */
@Service
public class TaskSummary {

    private final TaskRepository taskRepository;

    public TaskSummary(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public SummaryResponse countTasks() {
        List<Task> tasks = taskRepository.findAll();
        return new SummaryResponse(
                countBy(tasks, Status.class, Task::getStatus),
                countBy(tasks, Priority.class, Task::getPriority));
    }

    private static <G extends Enum<G>> Map<G, Long> countBy(
            List<Task> tasks, Class<G> groupType, Function<Task, G> groupOfTask) {
        Map<G, Long> counts =
                tasks.stream()
                        .collect(
                                Collectors.groupingBy(
                                        groupOfTask,
                                        () -> new EnumMap<>(groupType),
                                        Collectors.counting()));
        Arrays.stream(groupType.getEnumConstants()).forEach(group -> counts.putIfAbsent(group, 0L));
        return counts;
    }
}
