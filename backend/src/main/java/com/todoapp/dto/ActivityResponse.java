package com.todoapp.dto;

import com.todoapp.model.ActivityEvent;
import com.todoapp.model.EventType;
import java.time.Instant;

/** One activity event, as the app sends it to the browser. */
public record ActivityResponse(EventType type, String taskTitle, Instant happenedAt) {

    public static ActivityResponse from(ActivityEvent event) {
        return new ActivityResponse(event.type(), event.taskTitle(), event.happenedAt());
    }
}
