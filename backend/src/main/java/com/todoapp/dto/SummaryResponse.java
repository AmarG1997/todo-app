package com.todoapp.dto;

import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import java.util.Map;

/** The number of tasks for each status and for each priority. */
public record SummaryResponse(Map<Status, Long> byStatus, Map<Priority, Long> byPriority) {}
