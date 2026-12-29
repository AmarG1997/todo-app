package com.todoapp.controller;

import com.todoapp.dto.SummaryResponse;
import com.todoapp.service.TaskSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Answers the request for the totals on the Summary page. */
@RestController
public class SummaryController {

    private final TaskSummary taskSummary;

    public SummaryController(TaskSummary taskSummary) {
        this.taskSummary = taskSummary;
    }

    @GetMapping("/api/summary")
    public SummaryResponse countTasks() {
        return taskSummary.countTasks();
    }
}
