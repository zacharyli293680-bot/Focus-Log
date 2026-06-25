package com.example.focuslog.focuslog_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "pomodoro_settings")
public class PomodoroSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int workMin;
    private int breakMin;
    private int longBreakMin;
    private int rounds;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    @JsonIgnore
    private User user;

    public PomodoroSettings() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getWorkMin() { return workMin; }
    public void setWorkMin(int workMin) { this.workMin = workMin; }

    public int getBreakMin() { return breakMin; }
    public void setBreakMin(int breakMin) { this.breakMin = breakMin; }

    public int getLongBreakMin() { return longBreakMin; }
    public void setLongBreakMin(int longBreakMin) { this.longBreakMin = longBreakMin; }

    public int getRounds() { return rounds; }
    public void setRounds(int rounds) { this.rounds = rounds; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
