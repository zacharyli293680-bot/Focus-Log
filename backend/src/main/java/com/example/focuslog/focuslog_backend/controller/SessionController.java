package com.example.focuslog.focuslog_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.focuslog.focuslog_backend.model.Session;
import com.example.focuslog.focuslog_backend.model.Task;
import com.example.focuslog.focuslog_backend.model.User;
import com.example.focuslog.focuslog_backend.repository.SessionRepository;
import com.example.focuslog.focuslog_backend.repository.SubjectRepository;
import com.example.focuslog.focuslog_backend.repository.TaskRepository;
import com.example.focuslog.focuslog_backend.repository.UserRepository;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class SessionController {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    // Confirms the task exists AND belongs to a subject owned by the current user, else 403.
    private Task requireOwnedTask(Long taskId) {
        return taskRepository.findByIdAndSubject_Owner_Id(taskId, getCurrentUser().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    // All sessions for the current user, newest first — mirrors the frontend's full session log
    @GetMapping
    public List<Session> getAllSessions() {
        return sessionRepository.findByTask_Subject_Owner_IdOrderByIdDesc(getCurrentUser().getId());
    }

    // Sessions for one task (e.g. for a task-detail view)
    @GetMapping("/task/{taskId}")
    public List<Session> getSessionsForTask(@PathVariable Long taskId) {
        requireOwnedTask(taskId);
        return sessionRepository.findByTaskId(taskId);
    }

    // Sessions for one subject (across all its tasks) — useful for Stats/goals
    @GetMapping("/subject/{subjectId}")
    public List<Session> getSessionsForSubject(@PathVariable Long subjectId) {
        subjectRepository.findByIdAndOwnerId(subjectId, getCurrentUser().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        return sessionRepository.findByTask_Subject_Id(subjectId);
    }

    // Log a new session — called when a stopwatch stops or a Pomodoro round finishes
    @PostMapping("/task/{taskId}")
    public ResponseEntity<Session> logSession(@PathVariable Long taskId, @RequestBody Session session) {
        Task task = requireOwnedTask(taskId);
        session.setTask(task);
        return ResponseEntity.ok(sessionRepository.save(session));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long id) {
        sessionRepository.findByIdAndTask_Subject_Owner_Id(id, getCurrentUser().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        sessionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
