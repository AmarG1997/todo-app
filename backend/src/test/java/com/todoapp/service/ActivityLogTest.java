package com.todoapp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.todoapp.model.ActivityEvent;
import com.todoapp.model.EventType;
import com.todoapp.repository.ActivityRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataAccessResourceFailureException;

/** Checks the queue and its worker. */
@Timeout(20)
class ActivityLogTest {

    private static final Instant NOW = Instant.parse("2027-01-10T08:00:00Z");

    private final ActivityRepository activityRepository = mock(ActivityRepository.class);
    private final ActivityLog activityLog =
            new ActivityLog(activityRepository, Clock.fixed(NOW, ZoneId.of("Asia/Kolkata")));

    @Test
    void oneWorkerSavesEventsInOrderWhileTheAppRuns() throws InterruptedException {
        CountDownLatch savedEvents = new CountDownLatch(2);
        Set<String> workerNames = ConcurrentHashMap.newKeySet();
        doAnswer(
                        ignored -> {
                            workerNames.add(Thread.currentThread().getName());
                            savedEvents.countDown();
                            return null;
                        })
                .when(activityRepository)
                .save(any());

        activityLog.start();
        activityLog.add(EventType.ADDED, "First");
        activityLog.add(EventType.DONE, "Second");

        assertThat(savedEvents.await(5, TimeUnit.SECONDS)).isTrue();
        activityLog.stop();
        assertThat(workerNames).containsExactly("activity-log");
        assertThat(findSavedEvents(2))
                .containsExactly(
                        new ActivityEvent(EventType.ADDED, "First", NOW),
                        new ActivityEvent(EventType.DONE, "Second", NOW));
    }

    @Test
    void goesOnWithTheNextEventAfterAFailedSave() throws InterruptedException {
        doThrow(new DataAccessResourceFailureException("away"))
                .doNothing()
                .when(activityRepository)
                .save(any());

        activityLog.start();
        activityLog.add(EventType.ADDED, "Cannot be saved");
        activityLog.add(EventType.ADDED, "Next");
        activityLog.stop();

        assertThat(findSavedEvents(2))
                .extracting(ActivityEvent::taskTitle)
                .containsExactly("Cannot be saved", "Next");
    }

    @Test
    void savesWaitingEventsWhenTheAppStops() throws InterruptedException {
        CountDownLatch firstSaveStarted = new CountDownLatch(1);
        CountDownLatch databaseIsReady = new CountDownLatch(1);
        doAnswer(
                        ignored -> {
                            firstSaveStarted.countDown();
                            databaseIsReady.await();
                            return null;
                        })
                .doNothing()
                .when(activityRepository)
                .save(any());
        activityLog.start();
        activityLog.add(EventType.ADDED, "Being saved");
        assertThat(firstSaveStarted.await(5, TimeUnit.SECONDS)).isTrue();
        activityLog.add(EventType.ADDED, "Still waiting 1");
        activityLog.add(EventType.ADDED, "Still waiting 2");

        databaseIsReady.countDown();
        activityLog.stop();

        assertThat(findSavedEvents(3))
                .extracting(ActivityEvent::taskTitle)
                .containsExactly("Being saved", "Still waiting 1", "Still waiting 2");
    }

    @Test
    void leavesAnEventOutWhenTheQueueIsFull() throws InterruptedException {
        doNothing().when(activityRepository).save(any());
        // The worker has not started yet, so nothing leaves the queue.
        for (int number = 1; number <= 1000; number++) {
            activityLog.add(EventType.ADDED, "Task " + number);
        }

        activityLog.add(EventType.ADDED, "One too many");

        activityLog.start();
        activityLog.stop();
        assertThat(findSavedEvents(1000))
                .extracting(ActivityEvent::taskTitle)
                .contains("Task 1", "Task 1000")
                .doesNotContain("One too many");
    }

    private List<ActivityEvent> findSavedEvents(int expectedNumber) {
        ArgumentCaptor<ActivityEvent> events = ArgumentCaptor.forClass(ActivityEvent.class);
        verify(activityRepository, times(expectedNumber)).save(events.capture());
        return events.getAllValues();
    }
}
