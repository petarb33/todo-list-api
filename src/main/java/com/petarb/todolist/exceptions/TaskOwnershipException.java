package com.petarb.todolist.exceptions;

public class TaskOwnershipException extends RuntimeException {
    public TaskOwnershipException(Long id) {
        super("You are not owner of the task with id: " + id);
    }
}
