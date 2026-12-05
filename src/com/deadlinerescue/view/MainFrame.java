package com.deadlinerescue.view;

import com.deadlinerescue.controller.AppController;
import com.deadlinerescue.model.Task;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Main application window and page navigation. */
public class MainFrame extends JFrame {
    private static final String DASHBOARD = "dashboard";
    private static final String PRIORITY = "priority";
    private static final String FOCUS = "focus";
    private static final String NOTIFICATIONS = "notifications";
    private static final String TASKS = "tasks";
    private static final String STATISTICS = "statistics";
    private static final String SETTINGS = "settings";
    private static final String TASK_DETAIL = "taskdetail";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final SidebarPanel sidebar;
    private final TaskDetailPanel taskDetailPanel;
    private String currentPage = FOCUS;
    private String pageBeforeDetail = TASKS;

    public MainFrame(AppController appController) {
        super("Deadline Rescue V1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(990, 640));
        setSize(990, 640);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_APP);
        setLayout(new BorderLayout());

        pages.setBackground(Theme.BG_APP);
        pages.add(new DashboardPanel(appController), DASHBOARD);
        taskDetailPanel = new TaskDetailPanel(appController, this::showPage, this::backFromTaskDetail);
        pages.add(new PriorityPanel(appController, this::showPage, this::openTaskDetail), PRIORITY);
        pages.add(taskDetailPanel, TASK_DETAIL);
        pages.add(new FocusPanel(appController, this::showPage), FOCUS);
        pages.add(new NotificationPanel(appController), NOTIFICATIONS);
        pages.add(new TaskListPanel(appController, this::showPage, this::openTaskDetail), TASKS);
        pages.add(createPlaceholder("STATISTICS", "Ringkasan produktivitas akan tampil di sini."), STATISTICS);
        pages.add(createPlaceholder("SETTINGS", "Atur preferensi aplikasi."), SETTINGS);

        sidebar = new SidebarPanel(this::showPage, this::logout);
        add(sidebar, BorderLayout.WEST);
        add(pages, BorderLayout.CENTER);
        showPage(FOCUS);
    }

    private void showPage(String page) {
        currentPage = page;
        cardLayout.show(pages, page);
        String activeMenu = NOTIFICATIONS.equals(page) ? FOCUS : TASK_DETAIL.equals(page) ? TASKS : page;
        sidebar.setActivePage(activeMenu);
    }

    /** Opens the Task Detail page for the given task (used by Priority Center and the task list). */
    public void openTaskDetail(Task task) {
        if (!TASK_DETAIL.equals(currentPage)) {
            pageBeforeDetail = currentPage;
        }
        taskDetailPanel.showTask(task);
        showPage(TASK_DETAIL);
    }

    /** Back button on Task Detail: returns to the page that opened it (Tasks, Priority Center, ...). */
    private void backFromTaskDetail() {
        showPage(pageBeforeDetail);
    }

    private JPanel createPlaceholder(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Theme.BG_APP);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER_BAR);
        header.setBorder(new EmptyBorder(17, 24, 17, 24));
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(20, Font.BOLD));
        heading.setForeground(Theme.TEXT);
        header.add(heading, BorderLayout.WEST);
        page.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new FlowLayout(FlowLayout.CENTER));
        content.setBackground(Theme.BG_APP);
        JLabel message = new JLabel(subtitle, SwingConstants.CENTER);
        message.setForeground(Theme.TEXT_MUTED);
        message.setFont(Theme.font(14, Font.PLAIN));
        content.add(message);
        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private void logout() {
        dispose();
    }

    public static String pageForMenu(String menu) {
        switch (menu) {
            case "Dashboard":
                return DASHBOARD;
            case "Priority Center":
                return PRIORITY;
            case "Focus Mode":
                return FOCUS;
            case "Tasks":
                return TASKS;
            case "Statistics":
                return STATISTICS;
            case "Settings":
                return SETTINGS;
            default:
                throw new IllegalArgumentException("Unknown page: " + menu);
        }
    }
}