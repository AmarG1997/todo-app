package com.todoapp.controller;

import com.todoapp.dto.ActivityResponse;
import com.todoapp.service.ActivityService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Answers the request for the recent activity on the Summary page. */
@RestController
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/api/activity")
    public List<ActivityResponse> findLatestEvents() {
        return activityService.findLatestEvents();
    }
}
