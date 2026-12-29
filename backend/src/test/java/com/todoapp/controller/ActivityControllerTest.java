package com.todoapp.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.todoapp.dto.ActivityResponse;
import com.todoapp.model.EventType;
import com.todoapp.service.ActivityService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Checks the answers of the activity API. */
@WebMvcTest(ActivityController.class)
class ActivityControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ActivityService activityService;

    @Test
    void returnsTheLatestEvents() throws Exception {
        Instant moment = Instant.parse("2027-01-10T08:00:00Z");
        when(activityService.findLatestEvents())
                .thenReturn(List.of(new ActivityResponse(EventType.DONE, "Buy milk", moment)));

        mockMvc.perform(get("/api/activity"))
                .andExpect(status().isOk())
                .andExpect(
                        content()
                                .json(
                                        """
                                        [{"type": "DONE", "taskTitle": "Buy milk",
                                          "happenedAt": "2027-01-10T08:00:00Z"}]
                                        """));
    }

    @Test
    void returnsEmptyListWhenNothingHasHappened() throws Exception {
        when(activityService.findLatestEvents()).thenReturn(List.of());

        mockMvc.perform(get("/api/activity"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void answers500WhenTheDatabaseIsAway() throws Exception {
        when(activityService.findLatestEvents())
                .thenThrow(new DataAccessResourceFailureException("away"));

        mockMvc.perform(get("/api/activity"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Something went wrong"));
    }
}
