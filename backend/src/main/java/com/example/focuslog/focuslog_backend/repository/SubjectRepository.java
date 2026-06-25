package com.example.focuslog.focuslog_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.focuslog.focuslog_backend.model.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByOwnerId(Long ownerId);
    Optional<Subject> findByIdAndOwnerId(Long id, Long ownerId);
}
