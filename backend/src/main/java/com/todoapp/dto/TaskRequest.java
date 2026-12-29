package com.todoapp.dto;

import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tools.jackson.databind.annotation.JsonDeserialize;

/** What the browser sends to add or change a task, with the checks for each field. */
public record TaskRequest(
        @NotNull(message = TaskRequest.TITLE_LENGTH_MESSAGE)
                @Size(min = 1, max = 200, message = TaskRequest.TITLE_LENGTH_MESSAGE)
                // Cc are control characters. Cs are broken halves of a character, such as half an
                // emoji, which PostgreSQL cannot save.
                @Pattern(
                        regexp = "[^\\p{Cc}\\p{Cs}]*",
                        message = "Title must not contain hidden control characters.")
                // An empty title is the job of @Size, so that the user sees only one message.
                @Pattern(
                        regexp = "(?s)|.*[^\\p{Cc}\\p{Cf}\\p{Cs}\\p{Z}].*",
                        message = "Title must have at least one visible character.")
                String title,
        @NotNull(message = "Due date is missing.")
                @AllowedDueDate
                @JsonDeserialize(converter = DueDateReader.class)
                LocalDate dueDate,
        @NotNull(message = "Priority is missing.") Priority priority,
        // May be missing: then the tick stays as it is.
        Status status) {

    private static final String TITLE_LENGTH_MESSAGE = "Title must have 1 to 200 characters.";

    public TaskRequest {
        title = title == null ? null : title.strip();
    }
}
