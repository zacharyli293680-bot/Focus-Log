package com.example.focuslog.focuslog_backend.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.focuslog.focuslog_backend.model.FileMetadata;
import com.example.focuslog.focuslog_backend.model.Subject;
import com.example.focuslog.focuslog_backend.model.Task;
import com.example.focuslog.focuslog_backend.model.User;
import com.example.focuslog.focuslog_backend.repository.FileMetadataRepository;
import com.example.focuslog.focuslog_backend.repository.SessionRepository;
import com.example.focuslog.focuslog_backend.repository.SubjectRepository;
import com.example.focuslog.focuslog_backend.repository.TaskRepository;
import com.example.focuslog.focuslog_backend.repository.UserRepository;

@RestController
@RequestMapping("/api/subjects/{subjectId}/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private FileMetadataRepository fileMetadataRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.uploads-dir:uploads}")
    private String uploadsDirStr;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    // Confirms the subject exists AND is owned by the current user, else 403.
    private Subject requireOwnedSubject(Long subjectId) {
        return subjectRepository.findByIdAndOwnerId(subjectId, getCurrentUser().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    @GetMapping
    public ResponseEntity<List<Task>> getTasksForSubject(@PathVariable Long subjectId) {
        requireOwnedSubject(subjectId);
        return ResponseEntity.ok(taskRepository.findBySubjectId(subjectId));
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@PathVariable Long subjectId, @RequestBody Task task) {
        Subject subject = requireOwnedSubject(subjectId);
        task.setSubject(subject);
        return ResponseEntity.ok(taskRepository.save(task));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<Task> updateTask(@PathVariable Long subjectId, @PathVariable Long taskId, @RequestBody Task updated) {
        requireOwnedSubject(subjectId);
        return taskRepository.findById(taskId)
                .filter(task -> task.getSubject().getId().equals(subjectId))
                .map(existing -> {
                    existing.setName(updated.getName());
                    existing.setAccumulated(updated.getAccumulated());
                    existing.setRunning(updated.isRunning());
                    existing.setStartedAt(updated.getStartedAt());
                    existing.setDue(updated.getDue());
                    existing.setCompleted(updated.isCompleted());
                    existing.setPriority(updated.getPriority());
                    existing.setWeight(updated.getWeight());
                    existing.setNote(updated.getNote());
                    return ResponseEntity.ok(taskRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long subjectId, @PathVariable Long taskId) {
        requireOwnedSubject(subjectId);
        return taskRepository.findById(taskId)
                .filter(task -> task.getSubject().getId().equals(subjectId))
                .map(task -> {
                    // Delete in FK order: sessions → files → task
                    sessionRepository.deleteAll(sessionRepository.findByTaskId(taskId));
                    List<FileMetadata> files = fileMetadataRepository.findByTask_Id(taskId);
                    for (FileMetadata f : files) {
                        try {
                            Files.deleteIfExists(Paths.get(uploadsDirStr).toAbsolutePath().resolve(f.getStoredFilename()));
                        } catch (IOException ignored) { /* best-effort: DB record is removed regardless */ }
                    }
                    fileMetadataRepository.deleteAll(files);
                    taskRepository.deleteById(taskId);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
