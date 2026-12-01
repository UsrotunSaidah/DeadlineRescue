package com.deadlinerescue.model;

public class UserSettings {
    private String theme;
    private int reminderMinutesBefore;
    private boolean notificationsEnabled;

    public UserSettings() {
        this.theme = "Light";
        this.reminderMinutesBefore = 15;
        this.notificationsEnabled = true;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public int getReminderMinutesBefore() {
        return reminderMinutesBefore;
    }

    public void setReminderMinutesBefore(int reminderMinutesBefore) {
        this.reminderMinutesBefore = reminderMinutesBefore;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }
}
