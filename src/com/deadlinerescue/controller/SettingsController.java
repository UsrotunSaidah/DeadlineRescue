package com.deadlinerescue.controller;

import com.deadlinerescue.model.UserSettings;

public class SettingsController {
    private UserSettings settings = new UserSettings();

    public UserSettings getSettings() {
        return settings;
    }

    public void updateSettings(UserSettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("Settings cannot be null.");
        }
        this.settings = settings;
    }

    public void setTheme(String theme) {
        settings.setTheme(theme);
    }

    public void setNotificationsEnabled(boolean enabled) {
        settings.setNotificationsEnabled(enabled);
    }

    public void setReminderMinutesBefore(int minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("Reminder minutes cannot be negative.");
        }
        settings.setReminderMinutesBefore(minutes);
    }
}
