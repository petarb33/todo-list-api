package com.petarb.todolist.services;

import com.petarb.todolist.dto.TaskRequest;
import com.petarb.todolist.dto.TaskResponse;
import com.petarb.todolist.exceptions.TaskAlreadyExistsException;
import com.petarb.todolist.exceptions.TaskNotFoundException;
import com.petarb.todolist.exceptions.TaskOwnershipException;
import com.petarb.todolist.models.AppUser;
import com.petarb.todolist.models.Task;
import com.petarb.todolist.repositories.TaskRepository;
import org.hibernate.validator.constraints.Mod10Check;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private AppUser owner;

    @BeforeEach
    public void setUp() {
        owner = new AppUser();
        owner.setId(1L);
        owner.setEmail("owner@example.com");
        owner.setRole("USER");
    }

    private Task existingTask(Long id, AppUser user) {
        Task task = new Task();
        task.setId(id);
        task.setTitle("Buy milk");
        task.setDescription("2 litres");
        task.setCreatedAt(Instant.now());
        task.setAppUser(user);
        return task;
    }

    @Test
    void addTask_persistsAndReturnsResponse(){
        TaskRequest request = new TaskRequest("Buy milk", "2 litres");

        when(taskRepository.findByTitleAndUser("Buy milk", 1L)).thenReturn(Optional.empty());

        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(10L);
            return t;
        });

        TaskResponse response = taskService.addTask(request, owner);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Buy milk");
        assertThat(response.description()).isEqualTo("2 litres");
        assertThat(response.appUser().id()).isEqualTo(1L);
        assertThat(response.appUser().email()).isEqualTo("owner@example.com");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void addTask_whenDuplicateTitleForUser_throwsAndDoesNotSave(){
        TaskRequest request = new TaskRequest("Buy milk", "2 litres");
        when(taskRepository.findByTitleAndUser("Buy milk", 1L)).thenReturn(Optional.of(existingTask(10L,owner)));

        assertThatThrownBy(() -> taskService.addTask(request, owner))
                .isInstanceOf(TaskAlreadyExistsException.class);

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void deleteTask_whenOwner_deletes() {
        Task task = existingTask(10L, owner);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        taskService.deleteTask(10L, owner);

        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTask_whenMissing_throwsNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(99L, owner))
                .isInstanceOf(TaskNotFoundException.class);

        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void deleteTask_whenNotOwner_throwsOwnership() {
        AppUser otherUser = new AppUser();
        otherUser.setId(2L);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(existingTask(10L, owner)));

        assertThatThrownBy(() -> taskService.deleteTask(10L, otherUser))
                .isInstanceOf(TaskOwnershipException.class);

        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void updateTask_whenOwner_updatesFields() {
        Task task = existingTask(10L, owner);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse response = taskService.updateTask(
                10L, new TaskRequest("Buy bread", "sourdough"), owner);

        assertThat(response.title()).isEqualTo("Buy bread");
        assertThat(response.description()).isEqualTo("sourdough");
        assertThat(task.getTitle()).isEqualTo("Buy bread");
    }

    @Test
    void updateTask_whenNotOwner_throwsOwnership() {
        AppUser otherUser = new AppUser();
        otherUser.setId(2L);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(existingTask(10L, owner)));

        assertThatThrownBy(() -> taskService.updateTask(
                10L, new TaskRequest("x", "y"), otherUser))
                .isInstanceOf(TaskOwnershipException.class);

        verify(taskRepository, never()).save(any(Task.class));
    }
}
