package com.petarb.todolist.controllers;

import com.petarb.todolist.dto.TaskRequest;
import com.petarb.todolist.dto.TaskResponse;
import com.petarb.todolist.security.AppUserPrincipal;
import com.petarb.todolist.services.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/task")
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest taskRequest, @AuthenticationPrincipal AppUserPrincipal principal) {
        TaskResponse response = taskService.addTask(taskRequest, principal.getAppUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/task/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id,
                                           @AuthenticationPrincipal AppUserPrincipal principal) {
        taskService.deleteTask(id, principal.getAppUser());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/task/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest taskRequest, @AuthenticationPrincipal AppUserPrincipal principal) {
        TaskResponse response = taskService.updateTask(id, taskRequest, principal.getAppUser());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/task")
    public ResponseEntity<PagedModel<TaskResponse>> getTasks(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<TaskResponse> page = taskService.getAllTasks(principal.getAppUser(), pageable);
        return ResponseEntity.ok(new PagedModel<>(page));
    }
}
