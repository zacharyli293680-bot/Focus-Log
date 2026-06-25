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
@RequestMapping("/api/subjects")
@CrossOrigin(origins = "*")
public class SubjectController {

    @Autowired
    private SubjectRepository repository;

    @Autowired
    private TaskRepository taskRepository;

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

    @GetMapping
    public List<Subject> getAllSubjects() {
        return repository.findByOwnerId(getCurrentUser().getId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Subject> getSubjectById(@PathVariable Long id) {
        return repository.findByIdAndOwnerId(id, getCurrentUser().getId())
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    @PostMapping
    public Subject createSubject(@RequestBody Subject subject) {
        subject.setOwner(getCurrentUser());
        return repository.save(subject);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Subject> updateSubject(@PathVariable Long id, @RequestBody Subject updated) {
        return repository.findByIdAndOwnerId(id, getCurrentUser().getId())
                .map(existing -> {
                    existing.setName(updated.getName());
                    existing.setCourse(updated.isCourse());
                    existing.setCourseCode(updated.getCourseCode());
                    existing.setInstructor(updated.getInstructor());
                    existing.setCredits(updated.getCredits());
                    existing.setQuarter(updated.getQuarter());
                    existing.setDailyGoalMs(updated.getDailyGoalMs());
                    existing.setWeeklyGoalMs(updated.getWeeklyGoalMs());
                    return ResponseEntity.ok(repository.save(existing));
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        repository.findByIdAndOwnerId(id, getCurrentUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));

        // Delete in FK order: sessions → files → tasks → subject
        List<Task> tasks = taskRepository.findBySubjectId(id);
        for (Task task : tasks) {
            sessionRepository.deleteAll(sessionRepository.findByTaskId(task.getId()));
            deleteFilesForEntity(fileMetadataRepository.findByTask_Id(task.getId()));
        }
        taskRepository.deleteAll(tasks);

        deleteFilesForEntity(fileMetadataRepository.findBySubject_Id(id));

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void deleteFilesForEntity(List<FileMetadata> files) {
        for (FileMetadata f : files) {
            try {
                Files.deleteIfExists(Paths.get(uploadsDirStr).toAbsolutePath().resolve(f.getStoredFilename()));
            } catch (IOException ignored) { /* best-effort: DB record is removed regardless */ }
        }
        fileMetadataRepository.deleteAll(files);
    }
}
