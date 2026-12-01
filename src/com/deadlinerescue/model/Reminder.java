package com.deadlinerescue.model;

import java.time.LocalDateTime;

public class Reminder {
    private int id;
    private int taskId;
    private LocalDateTime reminderTime;
    private boolean sent;

    public Reminder() {
    }

    public Reminder(int id, int taskId, LocalDateTime reminderTime) {
        this.id = id;
        this.taskId = taskId;
        this.reminderTime = reminderTime;
        this.sent = false;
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

    public LocalDateTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalDateTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    public boolean isSent() {
        return sent;
    }

    public void setSent(boolean sent) {
        this.sent = sent;
    }
}
