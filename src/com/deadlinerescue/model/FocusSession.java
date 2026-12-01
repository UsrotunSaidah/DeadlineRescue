package com.deadlinerescue.model;

import java.time.LocalDateTime;

public class FocusSession {
    private int id;
    private int taskId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int durationMinutes;

    public FocusSession() {
    }

    public FocusSession(int id, int taskId, LocalDateTime startTime, int durationMinutes) {
        this.id = id;
        this.taskId = taskId;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
