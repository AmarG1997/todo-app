package com.todoapp.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.todoapp.model.ActivityEvent;
import com.todoapp.model.EventType;
import java.time.Instant;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

/** Checks the activity queries on a real PostgreSQL. */
@DataJpaTest
@Import({PostgresTestConfig.class, ActivityRepository.class})
class ActivityRepositoryIT {

    private static final Instant MOMENT = Instant.parse("2027-01-10T08:00:00Z");

    @Autowired private ActivityRepository activityRepository;

    @Test
    void returnsTheTenLatestEventsWithTheNewestFirst() {
        IntStream.rangeClosed(1, 12)
                .mapToObj(minute -> eventAt("Task " + minute, MOMENT.plusSeconds(minute * 60L)))
                .forEach(activityRepository::save);

        assertThat(activityRepository.findLatestEvents(10))
                .extracting(ActivityEvent::taskTitle)
                .containsExactly(
                        "Task 12", "Task 11", "Task 10", "Task 9", "Task 8", "Task 7", "Task 6",
                        "Task 5", "Task 4", "Task 3");
    }

    @Test
    void returnsEmptyListWhenNothingHasHappened() {
        assertThat(activityRepository.findLatestEvents(10)).isEmpty();
    }

    @Test
    void savesTitleThatLooksLikeSqlAsPlainText() {
        ActivityEvent event = eventAt("'); DROP TABLE tasks; --", MOMENT);

        activityRepository.save(event);

        assertThat(activityRepository.findLatestEvents(10)).containsExactly(event);
    }

    @ParameterizedTest
    @EnumSource(EventType.class)
    void savesEveryTypeOfEvent(EventType type) {
        ActivityEvent event = new ActivityEvent(type, "Buy milk", MOMENT);

        activityRepository.save(event);

        assertThat(activityRepository.findLatestEvents(10)).containsExactly(event);
    }

    private static ActivityEvent eventAt(String title, Instant moment) {
        return new ActivityEvent(EventType.ADDED, title, moment);
    }
}
