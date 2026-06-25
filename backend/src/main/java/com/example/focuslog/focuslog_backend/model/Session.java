package com.example.focuslog.focuslog_backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "sessions")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String date;       // "YYYY-MM-DD", matches frontend's todayStr() format
    private long durationMs;   // how long this session lasted, in milliseconds
    private String type;       // "manual" | "pomodoro"

    @ManyToOne
    @JoinColumn(name = "task_id")
    private Task task;

    public Session() {}

    public Session(String date, long durationMs, String type, Task task) {
        this.date = date;
        this.durationMs = durationMs;
        this.type = type;
        this.task = task;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Task getTask() { return task; }
    public void setTask(Task task) { this.task = task; }
}