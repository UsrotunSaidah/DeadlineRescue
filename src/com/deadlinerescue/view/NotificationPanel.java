package com.deadlinerescue.view;

import com.deadlinerescue.controller.AppController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Notifications and reminders page, hosted as a card in MainFrame. */
public class NotificationPanel extends JPanel {
    private final AppController appController;
    private final List<NotificationEntry> notifications = createSampleNotifications();
    private final JComboBox<String> categoryFilter =
            new JComboBox<>(new String[] {"All", "Deadlines", "Focus", "Tasks"});
    private final JPanel notificationList = new JPanel();
    private final JLabel unreadSummary = new JLabel();

    public NotificationPanel(AppController appController) {
        this.appController = appController;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_APP);
        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
        categoryFilter.addActionListener(event -> refreshNotifications());
        refreshNotifications();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER_BAR);
        header.setBorder(new EmptyBorder(15, 24, 15, 24));
        JLabel title = new JLabel("NOTIFICATIONS & REMINDERS");
        title.setFont(Theme.font(20, Font.BOLD));
        title.setForeground(Theme.TEXT);
        header.add(title, BorderLayout.WEST);

        JButton settings = createFlatButton("Reminder Settings", IconFactory.Type.SETTINGS);
        settings.setPreferredSize(new Dimension(190, 34));
        settings.setFont(Theme.font(12, Font.BOLD));
        settings.addActionListener(this::showReminderSettings);
        header.add(settings, BorderLayout.EAST);
        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBackground(Theme.BG_APP);
        content.setBorder(new EmptyBorder(14, 22, 16, 20));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        unreadSummary.setFont(Theme.font(13, Font.PLAIN));
        unreadSummary.setForeground(Theme.TEXT);
        unreadSummary.setBorder(new EmptyBorder(0, 2, 10, 0));
        unreadSummary.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(unreadSummary);
        top.add(createControls());
        top.add(Box.createVerticalStrut(10));

        JLabel listTitle = new JLabel("Notification List");
        listTitle.setFont(Theme.font(15, Font.BOLD));
        listTitle.setForeground(Theme.TEXT);
        listTitle.setBorder(new EmptyBorder(0, 2, 0, 0));
        listTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(listTitle);
        content.add(top, BorderLayout.NORTH);

        notificationList.setLayout(new GridLayout(0, 1, 0, 8));
        notificationList.setBackground(Theme.BG_APP);
        notificationList.setBorder(new EmptyBorder(2, 2, 4, 8));
        JScrollPane scroll = new JScrollPane(notificationList,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(Theme.BG_APP);
        scroll.getViewport().setBackground(Theme.BG_APP);
        styleScrollbar(scroll.getVerticalScrollBar());
        content.add(scroll, BorderLayout.CENTER);
        return content;
    }

    private JPanel createControls() {
        JPanel controls = new JPanel(new BorderLayout(10, 0));
        controls.setOpaque(false);
        controls.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel filter = new JPanel(new BorderLayout(8, 0));
        filter.setOpaque(false);
        JLabel filterLabel = new JLabel("Notification Category");
        filterLabel.setFont(Theme.font(12, Font.BOLD));
        filterLabel.setForeground(Theme.TEXT);
        filter.add(filterLabel, BorderLayout.WEST);
        categoryFilter.setFont(Theme.font(12, Font.PLAIN));
        categoryFilter.setForeground(Theme.TEXT);
        categoryFilter.setBackground(Theme.CARD);
        categoryFilter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.TAN), new EmptyBorder(4, 7, 4, 7)));
        categoryFilter.setPreferredSize(new Dimension(142, 32));
        categoryFilter.setRenderer((list, value, index, selected, focused) -> {
            JLabel item = new JLabel(value == null ? "" : value);
            item.setOpaque(true);
            item.setFont(Theme.font(12, Font.PLAIN));
            item.setBorder(new EmptyBorder(4, 6, 4, 6));
            item.setBackground(selected ? Theme.SAGE_LIGHT : Theme.CARD);
            item.setForeground(selected ? Theme.WHITE : Theme.TEXT);
            return item;
        });
        filter.add(categoryFilter, BorderLayout.CENTER);
        controls.add(filter, BorderLayout.WEST);

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton markRead = createFlatButton("Mark as Read", IconFactory.Type.CHECK);
        markRead.addActionListener(event -> markVisibleAsRead());
        JButton clear = createFlatButton("Clear Notifications", IconFactory.Type.TRASH);
        clear.addActionListener(event -> clearNotifications());
        actions.add(markRead);
        actions.add(clear);
        controls.add(actions, BorderLayout.EAST);
        return controls;
    }

    private JButton createFlatButton(String text, IconFactory.Type iconType) {
        JButton button = new JButton(text);
        button.setIcon(IconFactory.icon(iconType, Theme.TEXT));
        button.setIconTextGap(7);
        button.setFont(Theme.font(12, Font.PLAIN));
        button.setForeground(Theme.TEXT);
        button.setBackground(Theme.CARD);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.TAN), new EmptyBorder(6, 10, 6, 10)));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void refreshNotifications() {
        int unread = (int) notifications.stream().filter(notification -> !notification.isRead()).count();
        unreadSummary.setText("<html>You have <b>" + unread + "</b> unread notifications.</html>");
        notificationList.removeAll();
        for (NotificationEntry notification : notifications) {
            if (matchesFilter(notification)) {
                notificationList.add(new NotificationItemPanel(notification));
            }
        }
        notificationList.revalidate();
        notificationList.repaint();
    }

    private boolean matchesFilter(NotificationEntry notification) {
        String filter = (String) categoryFilter.getSelectedItem();
        if ("Deadlines".equals(filter)) {
            return notification.category == Category.OVERDUE || notification.category == Category.DEADLINE
                    || notification.category == Category.UPCOMING;
        }
        if ("Focus".equals(filter)) {
            return notification.category == Category.FOCUS;
        }
        if ("Tasks".equals(filter)) {
            return notification.category == Category.TASK || notification.category == Category.COMPLETED;
        }
        return true;
    }

    private void markVisibleAsRead() {
        for (NotificationEntry notification : notifications) {
            if (matchesFilter(notification)) {
                notification.setRead(true);
            }
        }
        refreshNotifications();
    }

    private void clearNotifications() {
        notifications.clear();
        refreshNotifications();
    }

    private void showReminderSettings(ActionEvent event) {
        Object[] options = {"5", "10", "15", "30"};
        int selected = Math.max(0, java.util.Arrays.asList(options).indexOf(
                String.valueOf(appController.getSettingsController().getSettings().getReminderMinutesBefore())));
        Object value = JOptionPane.showInputDialog(this, "Ingatkan sebelum deadline (menit):",
                "Reminder Settings", JOptionPane.PLAIN_MESSAGE, null, options, options[selected]);
        if (value != null) {
            appController.getSettingsController().setReminderMinutesBefore(Integer.parseInt(value.toString()));
        }
    }

    private static void styleScrollbar(JScrollBar scrollbar) {
        scrollbar.setPreferredSize(new Dimension(8, 0));
        scrollbar.setUnitIncrement(14);
        scrollbar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = Theme.SAGE_LIGHT;
                trackColor = Theme.BG_APP;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setVisible(false);
                return button;
            }
        });
    }

    private static List<NotificationEntry> createSampleNotifications() {
        List<NotificationEntry> samples = new ArrayList<>();
        samples.add(new NotificationEntry(Category.OVERDUE, "Overdue Alert: Laporan Keuangan Q3",
                "Deadline melewati batas, mohon segera diselesaikan. (Asli: 2 hari yang lalu)",
                "2 hari yang lalu", false));
        samples.add(new NotificationEntry(Category.DEADLINE, "Deadline Today: Meeting Persiapan Proyek",
                "Pekerjaan ini dijadwalkan selesai hari ini. Harap prioritaskan. (Asli: Hari Ini)",
                "Hari ini", false));
        samples.add(new NotificationEntry(Category.FOCUS, "Focus Session Complete: Desain Dashboard",
                "Sesi fokus 25 menit selesai. Istirahat sejenak sebelum melanjutkan.",
                "1 jam yang lalu", false));
        samples.add(new NotificationEntry(Category.TASK, "Task Reminder: Tinjau Dokumen Proposal",
                "Jangan lupa meninjau dokumen dan memperbarui catatan tugas.",
                "Kemarin", true));
        samples.add(new NotificationEntry(Category.COMPLETED, "Task Completed: Riset Kompetitor",
                "Tugas berhasil ditandai selesai. Kerja bagus!",
                "3 hari yang lalu", true));
        samples.add(new NotificationEntry(Category.UPCOMING, "Upcoming Deadline: Presentasi Produk",
                "Deadline tugas ini akan tiba dalam 3 hari.",
                "3 hari lagi", true));
        return samples;
    }

    enum Category {
        OVERDUE("OVERDUE", Theme.NOTIF_OVERDUE_BG, Theme.NOTIF_OVERDUE_ICON, Theme.RED),
        DEADLINE("DEADLINE", Theme.NOTIF_DEADLINE_BG, Theme.NOTIF_DEADLINE_ICON, Theme.NOTIF_DEADLINE_LABEL),
        FOCUS("FOCUS", Theme.NOTIF_FOCUS_BG, Theme.NOTIF_FOCUS_ICON, Theme.NOTIF_FOCUS_LABEL),
        TASK("TASK", Theme.NOTIF_TASK_BG, Theme.NOTIF_TASK_ICON, Theme.NOTIF_TASK_LABEL),
        COMPLETED("COMPLETED", Theme.NOTIF_COMPLETED_BG, Theme.NOTIF_COMPLETED_ICON,
                Theme.NOTIF_COMPLETED_LABEL),
        UPCOMING("UPCOMING", Theme.NOTIF_UPCOMING_BG, Theme.NOTIF_UPCOMING_ICON,
                Theme.NOTIF_UPCOMING_LABEL);

        final String label;
        private final Color background;
        private final Color iconColor;
        private final Color labelColor;

        Category(String label, Color background, Color iconColor, Color labelColor) {
            this.label = label;
            this.background = background;
            this.iconColor = iconColor;
            this.labelColor = labelColor;
        }

        Color background() {
            return background;
        }

        Color iconColor() {
            return iconColor;
        }

        Color labelColor() {
            return labelColor;
        }
    }

    static final class NotificationEntry {
        final Category category;
        final String title;
        final String description;
        final String time;
        private boolean read;

        NotificationEntry(Category category, String title, String description, String time, boolean read) {
            this.category = category;
            this.title = title;
            this.description = description;
            this.time = time;
            this.read = read;
        }

        boolean isRead() {
            return read;
        }

        void setRead(boolean read) {
            this.read = read;
        }
    }
}
