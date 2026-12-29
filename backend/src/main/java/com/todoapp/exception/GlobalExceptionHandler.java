package com.todoapp.exception;

import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;

/** Turns every error into a clear answer, in Spring's standard format ProblemDetail. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final Map<String, String> MESSAGES_FOR_UNREADABLE_FIELDS =
            Map.of(
                    "title", "Title must be text.",
                    "dueDate", "Due date must be a real date, written as YYYY-MM-DD.",
                    "priority", "Priority must be LOW, MEDIUM or HIGH.",
                    "status", "Status must be OPEN, DONE or OVERDUE.");

    @ExceptionHandler
    public ProblemDetail handleTaskNotFound(TaskNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler
    public ProblemDetail handleUnexpectedError(Exception exception) {
        log.error("An unexpected error happened.", exception);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
    }

    /** A field was read, but breaks one of the checks on the request. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        Map<String, String> messages = new TreeMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            messages.merge(error.getField(), error.getDefaultMessage(), (a, b) -> a + " " + b);
        }
        return ResponseEntity.badRequest().body(describeWrongFields(messages));
    }

    /** The request is not JSON, or a field has a value that does not fit its type. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        String field = findUnreadableField(exception);
        String message = MESSAGES_FOR_UNREADABLE_FIELDS.get(field);
        if (message == null) {
            return ResponseEntity.badRequest()
                    .body(
                            ProblemDetail.forStatusAndDetail(
                                    HttpStatus.BAD_REQUEST, "The request is not valid JSON."));
        }
        return ResponseEntity.badRequest().body(describeWrongFields(Map.of(field, message)));
    }

    /** The id in the address is not a number. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        return ResponseEntity.badRequest()
                .body(describeWrongFields(Map.of("id", "The task id must be a number.")));
    }

    private static ProblemDetail describeWrongFields(Map<String, String> messages) {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.BAD_REQUEST, String.join(" ", messages.values()));
        problem.setProperty("errors", messages);
        return problem;
    }

    private static String findUnreadableField(HttpMessageNotReadableException exception) {
        if (exception.getCause() instanceof JacksonException cause && !cause.getPath().isEmpty()) {
            return cause.getPath().getFirst().getPropertyName();
        }
        return "";
    }
}
