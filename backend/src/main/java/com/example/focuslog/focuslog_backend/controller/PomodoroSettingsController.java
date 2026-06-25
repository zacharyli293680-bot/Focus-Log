package com.example.focuslog.focuslog_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.focuslog.focuslog_backend.model.PomodoroSettings;
import com.example.focuslog.focuslog_backend.model.User;
import com.example.focuslog.focuslog_backend.repository.PomodoroSettingsRepository;
import com.example.focuslog.focuslog_backend.repository.UserRepository;

@RestController
@CrossOrigin(origins = "*")
public class PomodoroSettingsController {

    @Autowired
    private PomodoroSettingsRepository repo;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    @GetMapping("/api/pomodoro-settings")
    public ResponseEntity<PomodoroSettings> getSettings() {
        User user = getCurrentUser();
        PomodoroSettings settings = repo.findByUserId(user.getId()).orElse(null);
        if (settings != null) {
            return ResponseEntity.ok(settings);
        }
        PomodoroSettings defaults = new PomodoroSettings();
        defaults.setWorkMin(25);
        defaults.setBreakMin(5);
        defaults.setLongBreakMin(15);
        defaults.setRounds(4);
        defaults.setUser(user);
        return ResponseEntity.ok(repo.save(defaults));
    }

    @PutMapping("/api/pomodoro-settings")
    public ResponseEntity<PomodoroSettings> updateSettings(@RequestBody PomodoroSettings body) {
        User user = getCurrentUser();
        PomodoroSettings settings = repo.findByUserId(user.getId()).orElseGet(() -> {
            PomodoroSettings ps = new PomodoroSettings();
            ps.setUser(user);
            return ps;
        });
        settings.setWorkMin(body.getWorkMin());
        settings.setBreakMin(body.getBreakMin());
        settings.setLongBreakMin(body.getLongBreakMin());
        settings.setRounds(body.getRounds());
        return ResponseEntity.ok(repo.save(settings));
    }
}
