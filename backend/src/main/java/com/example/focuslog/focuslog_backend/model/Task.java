package com.example.focuslog.focuslog_backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private long accumulated; // milliseconds
    private boolean running;
    private Long startedAt;   // timestamp in ms, null if not running

    private String due;       // date string "YYYY-MM-DD", or null
    private boolean completed;
    private String priority;  // "none" | "low" | "medium" | "high"
    private Double weight;    // assignment weight %, or null
    private String note;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject;

    public Task() {}

    public Task(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getAccumulated() { return accumulated; }
    public void setAccumulated(long accumulated) { this.accumulated = accumulated; }

    public boolean isRunning() { return running; }
    public void setRunning(boolean running) { this.running = running; }

    public Long getStartedAt() { return startedAt; }
    public void setStartedAt(Long startedAt) { this.startedAt = startedAt; }

    public String getDue() { return due; }
    public void setDue(String due) { this.due = due; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
}