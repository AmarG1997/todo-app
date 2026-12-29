package com.todoapp.service;

import com.todoapp.dto.ActivityResponse;
import com.todoapp.repository.ActivityRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Gets the recent activity for the Summary page. */
@Service
public class ActivityService {

    private static final int NUMBER_OF_EVENTS = 10;

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public List<ActivityResponse> findLatestEvents() {
        return activityRepository.findLatestEvents(NUMBER_OF_EVENTS).stream()
                .map(ActivityResponse::from)
                .toList();
    }
}
