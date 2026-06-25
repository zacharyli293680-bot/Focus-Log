package com.example.focuslog.focuslog_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.focuslog.focuslog_backend.model.PomodoroSettings;

public interface PomodoroSettingsRepository extends JpaRepository<PomodoroSettings, Long> {
    Optional<PomodoroSettings> findByUserId(Long userId);
}
