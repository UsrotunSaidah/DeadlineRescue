package com.deadlinerescue.controller;

import com.deadlinerescue.model.Reminder;
import java.util.ArrayList;
import java.util.List;

public class ReminderController {
    private final List<Reminder> reminders = new ArrayList<>();
    private int nextId = 1;

    public Reminder createReminder(int taskId, java.time.LocalDateTime reminderTime) {
        Reminder reminder = new Reminder(nextId++, taskId, reminderTime);
        reminders.add(reminder);
        return reminder;
    }

    public boolean cancelReminder(int id) {
        return reminders.removeIf(reminder -> reminder.getId() == id);
    }

    public List<Reminder> getReminders() {
        return new ArrayList<>(reminders);
    }

    public List<Reminder> getPendingReminders(java.time.LocalDateTime now) {
        return reminders.stream()
                .filter(reminder -> !reminder.isSent())
                .filter(reminder -> !reminder.getReminderTime().isAfter(now))
                .toList();
    }

    public void markSent(int id) {
        reminders.stream()
                .filter(reminder -> reminder.getId() == id)
                .findFirst()
                .ifPresent(reminder -> reminder.setSent(true));
    }
}
