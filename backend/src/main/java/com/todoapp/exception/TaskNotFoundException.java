package com.todoapp.exception;

/** Says that there is no task with this id. */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(long id) {
        super("There is no task with the id " + id + ".");
    }
}
