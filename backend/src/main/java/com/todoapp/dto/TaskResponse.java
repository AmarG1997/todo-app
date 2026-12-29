package com.todoapp.dto;

import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import java.time.LocalDate;

/** One task, as the app sends it to the browser. */
public record TaskResponse(
        Long id, String title, LocalDate dueDate, Priority priority, Status status) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDueDate(),
                task.getPriority(),
                task.getStatus());
    }
}
