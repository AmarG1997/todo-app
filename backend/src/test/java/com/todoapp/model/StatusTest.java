package com.todoapp.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Checks the rule for "late". */
class StatusTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    @Test
    void openTaskDueYesterdayIsOverdue() {
        assertThat(Status.OPEN.forDueDate(YESTERDAY, TODAY)).isEqualTo(Status.OVERDUE);
    }

    @Test
    void taskDueTodayIsOpen() {
        assertThat(Status.OPEN.forDueDate(TODAY, TODAY)).isEqualTo(Status.OPEN);
    }

    @Test
    void overdueTaskMovedToTomorrowIsOpenAgain() {
        assertThat(Status.OVERDUE.forDueDate(TOMORROW, TODAY)).isEqualTo(Status.OPEN);
    }

    @Test
    void doneTaskStaysDoneAfterItsDueDate() {
        assertThat(Status.DONE.forDueDate(YESTERDAY, TODAY)).isEqualTo(Status.DONE);
    }
}
