package com.todoapp.service;

import com.todoapp.model.ActivityEvent;
import com.todoapp.model.EventType;
import com.todoapp.repository.ActivityRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Keeps new events in a queue, and saves them one by one with one background worker. */
@Service
public class ActivityLog {

    private static final Logger log = LoggerFactory.getLogger(ActivityLog.class);
    private static final int QUEUE_CAPACITY = 1000;
    private static final long WAIT_FOR_EVENT_MILLIS = 200;
    private static final Duration STOP_TIME_LIMIT = Duration.ofSeconds(8);

    private final BlockingQueue<ActivityEvent> waitingEvents =
            new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private final Thread worker =
            Thread.ofPlatform().name("activity-log").daemon().unstarted(this::saveWaitingEvents);
    private final ActivityRepository activityRepository;
    private final Clock clock;

    // Volatile, so that the worker sees the change that another thread makes.
    private volatile boolean isStopping;

    public ActivityLog(ActivityRepository activityRepository, Clock clock) {
        this.activityRepository = activityRepository;
        this.clock = clock;
    }

    /** Only drops the event in the queue, so the caller never waits for the database. */
    public void add(EventType type, String taskTitle) {
        boolean isAdded = waitingEvents.offer(new ActivityEvent(type, taskTitle, clock.instant()));
        if (!isAdded) {
            log.warn("The activity queue is full. An event of type {} was left out.", type);
        }
    }

    @PostConstruct
    void start() {
        worker.start();
    }

    /** Lets the worker save what is still waiting. Spring calls this when the app stops. */
    @PreDestroy
    void stop() throws InterruptedException {
        isStopping = true;
        boolean isFinished = worker.join(STOP_TIME_LIMIT);
        if (!isFinished) {
            log.warn(
                    "The app stopped while an event was still being saved. {} more were waiting.",
                    waitingEvents.size());
        }
    }

    private void saveWaitingEvents() {
        try {
            while (!isStopping || !waitingEvents.isEmpty()) {
                // The wait is short, so that the worker soon notices when the app stops.
                ActivityEvent event =
                        waitingEvents.poll(WAIT_FOR_EVENT_MILLIS, TimeUnit.MILLISECONDS);
                if (event != null) {
                    save(event);
                }
            }
        } catch (InterruptedException exception) {
            log.error("The activity worker was interrupted and has stopped.", exception);
            Thread.currentThread().interrupt();
        }
    }

    private void save(ActivityEvent event) {
        try {
            activityRepository.save(event);
        } catch (RuntimeException exception) {
            log.error("An event of type {} could not be saved.", event.type(), exception);
        }
    }
}
