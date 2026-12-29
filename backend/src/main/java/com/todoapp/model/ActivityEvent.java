package com.todoapp.model;

import java.time.Instant;

/** One thing that happened to a task. It keeps the title, so a deleted task still has a name. */
public record ActivityEvent(EventType type, String taskTitle, Instant happenedAt) {}
