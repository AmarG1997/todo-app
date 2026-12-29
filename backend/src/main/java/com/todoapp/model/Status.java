package com.todoapp.model;

import java.time.LocalDate;

/** The state of a task, with the one rule that decides when a task is late. */
public enum Status {
    OPEN,
    DONE,
    OVERDUE;

    /** Done stays Done. Any other task is Overdue from the day after its due date. */
    public Status forDueDate(LocalDate dueDate, LocalDate today) {
        if (this == DONE) {
            return DONE;
        }
        return dueDate.isBefore(today) ? OVERDUE : OPEN;
    }
}
