package com.deadlinerescue.controller;

import com.deadlinerescue.model.Subtask;
import com.deadlinerescue.model.Task;
import java.time.LocalDateTime;

public class AppController {
    private final TaskController taskController = new TaskController();
    private final ReminderController reminderController = new ReminderController();
    private final FocusController focusController = new FocusController();
    private final SettingsController settingsController = new SettingsController();
    private final PriorityController priorityController = new PriorityController(taskController);
    private final DashboardController dashboardController =
            new DashboardController(taskController, reminderController, focusController);

    public AppController() {
        taskController.addTask("UI Design: Landing Page Revisi", "Perbarui layout landing page.",
                LocalDateTime.now().plusDays(1), Task.Priority.HIGH);
        taskController.addTask("Koding API Login", "Implementasikan endpoint autentikasi.",
                LocalDateTime.now().plusDays(2), Task.Priority.MEDIUM);
        taskController.addTask("Research User Persona", "Rangkum hasil wawancara pengguna.",
                LocalDateTime.now().plusDays(3), Task.Priority.LOW);
        addSampleAcademicTasks();
    }

    private void addSampleAcademicTasks() {
        LocalDateTime now = LocalDateTime.now();

        Task finalProject = new Task(0, "Final Project PBO",
                "Membangun aplikasi desktop untuk mengelola data mahasiswa, dosen, dan mata kuliah dengan GUI.",
                now.plusHours(3), Task.Priority.HIGH);
        finalProject.setProject("Semester 5 | Mata Kuliah PBO");
        finalProject.setImportance(5);
        finalProject.setDifficulty(4);
        finalProject.setEstimatedHours(40);
        finalProject.setNotes("Ingat untuk menggunakan prinsip OOP. Buat user manual yang jelas. Deadline ketat!");
        finalProject.setTrackedSeconds(25 * 3600L + 30 * 60L);
        String[] finalSubtasks = {"Membuat desain UI.", "Membuat class diagram.", "Membuat class Java.",
            "Mengimplementasikan inheritance.", "Membuat GUI menggunakan Swing.", "Melakukan testing.",
            "Membuat dokumentasi."};
        for (int i = 0; i < finalSubtasks.length; i++) {
            finalProject.getSubtasks().add(new Subtask(finalSubtasks[i], i < 4));
        }
        finalProject.setStatus(Task.Status.IN_PROGRESS);
        taskController.addTask(finalProject);

        Task laporan = new Task(0, "Laporan Praktikum", "Susun laporan hasil praktikum modul 1-4.",
                now.plusDays(1), Task.Priority.HIGH);
        laporan.setProject("Semester 5 | Praktikum");
        laporan.setImportance(4);
        laporan.setDifficulty(3);
        laporan.setEstimatedHours(6);
        laporan.getSubtasks().add(new Subtask("Rangkum modul 1-2.", true));
        laporan.getSubtasks().add(new Subtask("Rangkum modul 3-4."));
        laporan.getSubtasks().add(new Subtask("Tambahkan analisis dan kesimpulan."));
        laporan.getSubtasks().add(new Subtask("Rapikan format laporan."));
        laporan.setStatus(Task.Status.IN_PROGRESS);
        taskController.addTask(laporan);

        Task makalah = new Task(0, "Makalah", "Tulis makalah tugas mata kuliah.",
                now.plusDays(1).plusHours(3), Task.Priority.MEDIUM);
        makalah.setProject("Semester 5 | Umum");
        makalah.setDifficulty(2);
        makalah.setEstimatedHours(4);
        taskController.addTask(makalah);

        Task buku = new Task(0, "Membaca buku", "Selesaikan bacaan bab 5-6.",
                now.plusDays(7), Task.Priority.LOW);
        buku.setProject("Personal");
        buku.setImportance(1);
        buku.setDifficulty(1);
        buku.setEstimatedHours(3);
        taskController.addTask(buku);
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

    public PriorityController getPriorityController() {
        return priorityController;
    }

    public DashboardController getDashboardController() {
        return dashboardController;
    }
}
