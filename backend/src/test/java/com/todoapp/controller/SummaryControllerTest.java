package com.todoapp.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.todoapp.dto.SummaryResponse;
import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.service.TaskSummary;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Checks the answers of the summary API. */
@WebMvcTest(SummaryController.class)
class SummaryControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private TaskSummary taskSummary;

    @Test
    void returnsTheTotals() throws Exception {
        when(taskSummary.countTasks())
                .thenReturn(
                        new SummaryResponse(
                                Map.of(Status.OPEN, 2L, Status.DONE, 1L, Status.OVERDUE, 0L),
                                Map.of(Priority.LOW, 0L, Priority.MEDIUM, 0L, Priority.HIGH, 3L)));

        mockMvc.perform(get("/api/summary"))
                .andExpect(status().isOk())
                .andExpect(
                        content()
                                .json(
                                        """
                                        {"byStatus": {"OPEN": 2, "DONE": 1, "OVERDUE": 0},
                                         "byPriority": {"LOW": 0, "MEDIUM": 0, "HIGH": 3}}
                                        """));
    }

    @Test
    void hidesTechnicalDetailsWhenSomethingBreaks() throws Exception {
        when(taskSummary.countTasks())
                .thenThrow(new DataAccessResourceFailureException("secret SQL detail"));

        mockMvc.perform(get("/api/summary"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Something went wrong"))
                .andExpect(content().string(not(containsString("secret"))));
    }

    @Test
    void refusesARequestThatIsNotAGet() throws Exception {
        mockMvc.perform(post("/api/summary")).andExpect(status().isMethodNotAllowed());
    }
}
