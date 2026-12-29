package com.todoapp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.todoapp.dto.ActivityResponse;
import com.todoapp.model.ActivityEvent;
import com.todoapp.model.EventType;
import com.todoapp.repository.ActivityRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

/** Checks how the recent activity is read. */
class ActivityServiceTest {

    private static final Instant MOMENT = Instant.parse("2027-01-10T08:00:00Z");

    private final ActivityRepository activityRepository = mock(ActivityRepository.class);
    private final ActivityService activityService = new ActivityService(activityRepository);

    @Test
    void returnsTheTenLatestEvents() {
        when(activityRepository.findLatestEvents(10))
                .thenReturn(List.of(new ActivityEvent(EventType.DONE, "Buy milk", MOMENT)));

        assertThat(activityService.findLatestEvents())
                .containsExactly(new ActivityResponse(EventType.DONE, "Buy milk", MOMENT));
    }

    @Test
    void returnsEmptyListWhenNothingHasHappened() {
        when(activityRepository.findLatestEvents(10)).thenReturn(List.of());

        assertThat(activityService.findLatestEvents()).isEmpty();
    }

    @Test
    void passesOnTheErrorWhenTheDatabaseIsAway() {
        when(activityRepository.findLatestEvents(10))
                .thenThrow(new DataAccessResourceFailureException("away"));

        assertThatThrownBy(activityService::findLatestEvents)
                .isInstanceOf(DataAccessResourceFailureException.class);
    }
}
