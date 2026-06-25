package com.example.focuslog.focuslog_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private boolean isCourse;
    private String courseCode;
    private String instructor;
    private Double credits;
    private String quarter;

    private long dailyGoalMs;
    private long weeklyGoalMs;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = true)
    @JsonIgnore
    private User owner;

    public Subject() {}

    public Subject(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isCourse() { return isCourse; }
    public void setCourse(boolean course) { this.isCourse = course; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public Double getCredits() { return credits; }
    public void setCredits(Double credits) { this.credits = credits; }

    public String getQuarter() { return quarter; }
    public void setQuarter(String quarter) { this.quarter = quarter; }

    public long getDailyGoalMs() { return dailyGoalMs; }
    public void setDailyGoalMs(long dailyGoalMs) { this.dailyGoalMs = dailyGoalMs; }

    public long getWeeklyGoalMs() { return weeklyGoalMs; }
    public void setWeeklyGoalMs(long weeklyGoalMs) { this.weeklyGoalMs = weeklyGoalMs; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}