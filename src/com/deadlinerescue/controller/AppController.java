package com.deadlinerescue.controller;

import com.deadlinerescue.model.Task;
import java.time.LocalDateTime;

public class AppController {
    private final TaskController taskController = new TaskController();
    private final ReminderController reminderController = new ReminderController();
    private final FocusController focusController = new FocusController();
    private final SettingsController settingsController = new SettingsController();
    private final DashboardController dashboardController =
            new DashboardController(taskController, reminderController, focusController);

    public AppController() {
        taskController.addTask("UI Design: Landing Page Revisi", "Perbarui layout landing page.",
                LocalDateTime.now().plusDays(1), Task.Priority.HIGH);
        taskController.addTask("Koding API Login", "Implementasikan endpoint autentikasi.",
                LocalDateTime.now().plusDays(2), Task.Priority.MEDIUM);
        taskController.addTask("Research User Persona", "Rangkum hasil wawancara pengguna.",
                LocalDateTime.now().plusDays(3), Task.Priority.LOW);
    }

    public TaskController getTaskController() {
        return taskController;
    }

    public ReminderController getReminderController() {
        return reminderController;
    }

    public FocusController getFocusController() {
        return focusController;
    }

    public SettingsController getSettingsController() {
        return settingsController;
    }

    public DashboardController getDashboardController() {
        return dashboardController;
    }
}
