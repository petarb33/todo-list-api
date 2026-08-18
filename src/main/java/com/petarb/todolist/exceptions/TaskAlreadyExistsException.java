package com.petarb.todolist.exceptions;

public class TaskAlreadyExistsException extends RuntimeException {
    public TaskAlreadyExistsException(String title) {
        super("Task with this title already exists: " + title);
    }
}
