package com.petarb.todolist.dto;

import com.petarb.todolist.models.AppUser;
import com.petarb.todolist.models.Task;

import java.time.Instant;

public record TaskResponse(
        Long id,
        String title,
        String description,
        Instant createdAt,
        UserSummary appUser
) {

    public record UserSummary(Long id, String email) {}

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getCreatedAt(),
                new UserSummary(task.getAppUser().getId(), task.getAppUser().getEmail())
        );
    }
}
