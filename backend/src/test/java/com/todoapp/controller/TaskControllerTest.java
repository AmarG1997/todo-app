package com.todoapp.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.todoapp.dto.TaskRequest;
import com.todoapp.dto.TaskResponse;
import com.todoapp.exception.TaskNotFoundException;
import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.service.TaskService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Checks the answers of the task API. */
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    private static final LocalDate DUE_DATE = LocalDate.of(2027, 1, 10);
    private static final TaskResponse MILK =
            new TaskResponse(7L, "Buy milk", DUE_DATE, Priority.HIGH, Status.OPEN);
    private static final String GOOD_JSON =
            """
            {"title": "Buy milk", "dueDate": "2027-01-10", "priority": "HIGH", "status": "DONE"}
            """;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private TaskService taskService;

    @Test
    void listsAllTasks() throws Exception {
        when(taskService.findAllTasks()).thenReturn(List.of(MILK));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(
                        content()
                                .json(
                                        """
                                        [{"id": 7, "title": "Buy milk", "dueDate": "2027-01-10",
                                          "priority": "HIGH", "status": "OPEN"}]
                                        """));
    }

    @Test
    void listsLateTasks() throws Exception {
        when(taskService.findOverdueTasks()).thenReturn(List.of(MILK));

        mockMvc.perform(get("/api/tasks/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Buy milk"));
    }

    @Test
    void addsTask() throws Exception {
        TaskRequest request = new TaskRequest("Buy milk", DUE_DATE, Priority.HIGH, Status.DONE);
        when(taskService.addTask(request)).thenReturn(MILK);

        mockMvc.perform(
                        post("/api/tasks")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(GOOD_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void changesTask() throws Exception {
        when(taskService.changeTask(eq(7L), any())).thenReturn(MILK);

        mockMvc.perform(
                        put("/api/tasks/7")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(GOOD_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Buy milk"));
    }

    @Test
    void deletesTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/7"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(taskService).deleteTask(7);
    }

    @ParameterizedTest
    @CsvSource(
            quoteCharacter = '`',
            value = {
                "`{\"title\": \" \", \"dueDate\": \"2027-01-10\", \"priority\": \"LOW\"}`, title",
                "`{\"title\": {}, \"dueDate\": \"2027-01-10\", \"priority\": \"LOW\"}`, title",
                "`{\"title\": \"Milk\", \"dueDate\": \"2027-02-30\", \"priority\": \"LOW\"}`, dueDate",
                "`{\"title\": \"Milk\", \"dueDate\": \"10.01.2027\", \"priority\": \"LOW\"}`, dueDate",
                "`{\"title\": \"Milk\", \"dueDate\": \"2027-01-10T10:00:00Z\", \"priority\": \"LOW\"}`, dueDate",
                "`{\"title\": \"Milk\", \"dueDate\": \"\", \"priority\": \"LOW\"}`, dueDate",
                "`{\"title\": \"Milk\", \"dueDate\": 20000, \"priority\": \"LOW\"}`, dueDate",
                "`{\"title\": \"Milk\", \"dueDate\": [2027, 1, 10], \"priority\": \"LOW\"}`, dueDate",
                "`{\"title\": \"Milk\", \"dueDate\": \"1999-12-31\", \"priority\": \"LOW\"}`, dueDate",
                "`{\"title\": \"Milk\", \"dueDate\": \"2027-01-10\", \"priority\": \"URGENT\"}`, priority",
                "`{\"title\": \"Milk\", \"dueDate\": \"2027-01-10\", \"priority\": \"\"}`, priority",
                "`{\"title\": \"Milk\", \"dueDate\": \"2027-01-10\", \"priority\": 1}`, priority",
                "`{\"title\": \"Milk\", \"dueDate\": \"2027-01-10\"}`, priority",
                "`{\"title\": \"Milk\", \"dueDate\": \"2027-01-10\", \"priority\": \"LOW\", \"status\": \"LATE\"}`, status"
            })
    void refusesBadInputAndNamesTheWrongField(String json, String wrongField) throws Exception {
        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty())
                .andExpect(jsonPath("$.errors." + wrongField).isNotEmpty())
                .andExpect(jsonPath("$.errors.length()").value(1));

        verifyNoInteractions(taskService);
    }

    @Test
    void refusesBadInputWhenChangingATask() throws Exception {
        mockMvc.perform(put("/api/tasks/7").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(3));

        verifyNoInteractions(taskService);
    }

    @Test
    void refusesBrokenJson() throws Exception {
        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("The request is not valid JSON."));
    }

    @Test
    void refusesIdThatIsNotANumber() throws Exception {
        mockMvc.perform(delete("/api/tasks/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").isNotEmpty());
    }

    @Test
    void answers404ForAnUnknownTask() throws Exception {
        when(taskService.changeTask(eq(99L), any())).thenThrow(new TaskNotFoundException(99));
        doThrow(new TaskNotFoundException(99)).when(taskService).deleteTask(99);

        mockMvc.perform(
                        put("/api/tasks/99")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(GOOD_JSON))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("There is no task with the id 99."));
    }

    @Test
    void hidesTechnicalDetailsWhenSomethingBreaks() throws Exception {
        when(taskService.findAllTasks())
                .thenThrow(new DataAccessResourceFailureException("secret SQL detail"));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Something went wrong"))
                .andExpect(content().string(not(containsString("secret"))));
    }

    @Test
    void opensTheReactAppOnTheSummaryAddress() throws Exception {
        mockMvc.perform(get("/summary")).andExpect(forwardedUrl("/index.html"));
    }
}
