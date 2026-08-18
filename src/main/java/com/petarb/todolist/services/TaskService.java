package com.petarb.todolist.services;

import com.petarb.todolist.dto.TaskRequest;
import com.petarb.todolist.dto.TaskResponse;
import com.petarb.todolist.exceptions.TaskAlreadyExistsException;
import com.petarb.todolist.exceptions.TaskNotFoundException;
import com.petarb.todolist.exceptions.TaskOwnershipException;
import com.petarb.todolist.models.AppUser;
import com.petarb.todolist.models.Task;
import com.petarb.todolist.repositories.TaskRepository;
import com.petarb.todolist.security.AppUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskResponse addTask(TaskRequest request, AppUser appUser) {
        Optional<Task> oldTask = taskRepository.findByTitleAndUser(request.title(), appUser.getId());

        if (oldTask.isPresent()) {
            throw new TaskAlreadyExistsException(request.title());
        }

        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setCreatedAt(Instant.now());
        task.setAppUser(appUser);
        taskRepository.save(task);

        return TaskResponse.from(task);
    }

    public void deleteTask(Long id, AppUser appUser) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        if(!task.getAppUser().getId().equals(appUser.getId())) {
            throw new TaskOwnershipException(id);
        }

        taskRepository.delete(task);
    }

    public TaskResponse updateTask(Long id, TaskRequest request, AppUser appUser) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        if(!task.getAppUser().getId().equals(appUser.getId())) {
            throw new TaskOwnershipException(id);
        }

        task.setTitle(request.title());
        task.setDescription(request.description());
        taskRepository.save(task);

        return TaskResponse.from(task);
    }

    public Page<TaskResponse> getAllTasks(AppUser user, Pageable pageable) {
        return taskRepository.findAllByUserId(user.getId(), pageable)
                .map(TaskResponse::from);
    }

}
