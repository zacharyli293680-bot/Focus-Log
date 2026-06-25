package com.example.focuslog.focuslog_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.focuslog.focuslog_backend.model.Session;

public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByTaskId(Long taskId);
    List<Session> findByTask_Subject_Id(Long subjectId);
    List<Session> findAllByOrderByIdDesc();
    List<Session> findByTask_Subject_Owner_IdOrderByIdDesc(Long ownerId);
    Optional<Session> findByIdAndTask_Subject_Owner_Id(Long id, Long ownerId);
}
