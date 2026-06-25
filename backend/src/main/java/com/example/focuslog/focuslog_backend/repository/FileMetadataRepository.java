package com.example.focuslog.focuslog_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.focuslog.focuslog_backend.model.FileMetadata;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {
    // Explicit association-path syntax (findBySubject_Id, not findBySubjectId) is required
    // because the entity exposes @Transient getSubjectId()/getTaskId() getters; without the
    // underscore Spring Data resolves the name to those transient properties and builds invalid JPQL.
    List<FileMetadata> findBySubject_Id(Long subjectId);
    List<FileMetadata> findByTask_Id(Long taskId);
    Optional<FileMetadata> findByIdAndSubject_Owner_Id(Long id, Long ownerId);
}
