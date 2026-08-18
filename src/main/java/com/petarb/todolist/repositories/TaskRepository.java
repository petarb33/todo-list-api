package com.petarb.todolist.repositories;

import com.petarb.todolist.models.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t FROM Task t where t.appUser.id = :id and t.title = :title")
    Optional<Task> findByTitleAndUser(String title, Long id);

    @Query("SELECT t FROM Task t where t.appUser.id = :id")
    Page<Task> findAllByUserId(Long id, Pageable pageable);
}
