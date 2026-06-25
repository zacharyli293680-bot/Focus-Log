package com.example.focuslog.focuslog_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.focuslog.focuslog_backend.model.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findBySubjectId(Long subjectId);
    Optional<Task> findByIdAndSubject_Owner_Id(Long id, Long ownerId);
}
