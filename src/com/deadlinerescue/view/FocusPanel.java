package com.deadlinerescue.view;

import com.deadlinerescue.controller.AppController;
import com.deadlinerescue.model.FocusSession;
import com.deadlinerescue.model.Task;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.geom.Arc2D;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** Pomodoro focus page with task selection and working focus/break timers. */
public class FocusPanel extends JPanel {
    private static final int FOCUS_MINUTES = 25;
    private static final int SHORT_BREAK_MINUTES = 5;
    private static final int LONG_BREAK_MINUTES = 15;
    private static final int SESSIONS_PER_CYCLE = 4;

    private final AppController appController;
    private final Consumer<String> pageListener;
    private final JComboBox<Task> taskPicker = new JComboBox<>();
    private final JLabel sessionNumberLabel = new JLabel();
    private final CircularProgress focusProgress = new CircularProgress(220, 12);
    private final CircularProgress breakProgress = new CircularProgress(120, 8);
    private final JButton startButton = new RoundedButton("START", Theme.SAGE, Theme.WHITE, false);
    private final JButton pauseButton = new RoundedButton("PAUSE", Theme.TAN, Theme.TEXT, false);
    private final JButton resetButton = new RoundedButton("RESET", Theme.CARD, Theme.RED, true);
    private final JButton breakButton = new RoundedButton("MULAI ISTIRAHAT", Theme.SAGE, Theme.WHITE, false);
    private final JPanel historyRows = new JPanel();
    private final Timer timer;
    private int focusSeconds = FOCUS_MINUTES * 60 - 42;
    private int breakSeconds = SHORT_BREAK_MINUTES * 60;
    private int activeBreakDuration = SHORT_BREAK_MINUTES * 60;
    private boolean focusRunning;
    private boolean breakRunning;
    private boolean breakStarted;

    public FocusPanel(AppController appController) {
        this(appController, page -> { });
    }

    public FocusPanel(AppController appController, Consumer<String> pageListener) {
        this.appController = appController;
        this.pageListener = pageListener;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_APP);

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        loadTasks();
        timer = new Timer(1000, this::onTimerTick);
        refreshView();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER_BAR);
        header.setBorder(new EmptyBorder(12, 24, 12, 24));

        JLabel title = new JLabel("POMODORO FOCUS MODE");
        title.setFont(Theme.font(20, Font.BOLD));
        title.setForeground(Theme.TEXT);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton notifications = new RoundedButton("", Theme.CARD, Theme.TEXT, false);
        notifications.setIcon(IconFactory.icon(IconFactory.Type.BELL, Theme.SAGE));
        notifications.setToolTipText("Notifications & Reminders");
        notifications.setPreferredSize(new Dimension(40, 36));
        notifications.addActionListener(event -> pageListener.accept("notifications"));

        JButton reminderSettings = new RoundedButton("Reminder Settings", Theme.CARD, Theme.TEXT, false);
        reminderSettings.setIcon(IconFactory.icon(IconFactory.Type.SETTINGS, Theme.TEXT));
        reminderSettings.setIconTextGap(8);
        reminderSettings.setPreferredSize(new Dimension(180, 36));
        reminderSettings.setFont(Theme.font(12, Font.BOLD));
        reminderSettings.addActionListener(event -> pageListener.accept("notifications"));
        actions.add(notifications);
        actions.add(reminderSettings);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Theme.BG_APP);
        content.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel leftColumn = new JPanel(new GridBagLayout());
        leftColumn.setOpaque(false);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.weightx = 1.0;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 10, 0);
        left.gridy = 0;
        left.weighty = 0;
        leftColumn.add(createTaskSelector(), left);
        left.gridy = 1;
        left.weighty = 0.70;
        left.insets = new Insets(0, 0, 12, 0);
        leftColumn.add(createFocusCard(), left);
        left.gridy = 2;
        left.weighty = 0.30;
        left.insets = new Insets(0, 0, 0, 0);
        leftColumn.add(createHistoryCard(), left);

        JPanel rightColumn = new JPanel(new GridBagLayout());
        rightColumn.setOpaque(false);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 0;
        right.weightx = 1.0;
        right.fill = GridBagConstraints.BOTH;
        right.gridy = 0;
        right.weighty = 0.25;
        right.insets = new Insets(0, 0, 12, 0);
        rightColumn.add(createSessionCard(), right);
        right.gridy = 1;
        right.weighty = 0.52;
        right.insets = new Insets(0, 0, 12, 0);
        rightColumn.add(createBreakCard(), right);
        right.gridy = 2;
        right.weighty = 0.23;
        right.insets = new Insets(0, 0, 0, 0);
        rightColumn.add(createTipCard(), right);

        GridBagConstraints column = new GridBagConstraints();
        column.gridy = 0;
        column.weighty = 1.0;
        column.fill = GridBagConstraints.BOTH;
        column.gridx = 0;
        column.weightx = 0.62;
        column.insets = new Insets(0, 0, 0, 16);
        content.add(leftColumn, column);
        column.gridx = 1;
        column.weightx = 0.38;
        column.insets = new Insets(0, 0, 0, 0);
        content.add(rightColumn, column);
        return content;
    }

    private JPanel createTaskSelector() {
        JPanel selector = new JPanel(new BorderLayout(8, 7));
        selector.setOpaque(false);

        JLabel label = new JLabel("Selected Task");
        label.setFont(Theme.font(13, Font.BOLD));
        label.setForeground(Theme.TEXT);
        selector.add(label, BorderLayout.NORTH);

        taskPicker.setFont(Theme.font(13, Font.PLAIN));
        taskPicker.setForeground(Theme.TEXT);
        taskPicker.setBackground(Theme.CARD);
        taskPicker.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton();
                arrow.setIcon(new DropdownArrowIcon());
                arrow.setBackground(Theme.CARD);
                arrow.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                arrow.setFocusPainted(false);
                arrow.setContentAreaFilled(false);
                arrow.setOpaque(false);
                arrow.setPreferredSize(new Dimension(34, 36));
                return arrow;
            }
        });
        taskPicker.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 2, 0, Theme.SAGE),
                new EmptyBorder(0, 10, 0, 10)));
        taskPicker.setPreferredSize(new Dimension(180, 36));
        taskPicker.setRenderer(taskRenderer());
        selector.add(taskPicker, BorderLayout.CENTER);
        return selector;
    }

    private ListCellRenderer<Task> taskRenderer() {
        return (list, task, index, selected, focused) -> {
            JLabel item = new JLabel(task == null ? "" : task.getTitle());
            item.setOpaque(true);
            item.setBorder(new EmptyBorder(5, 10, 5, 10));
            item.setBackground(selected ? Theme.SAGE_LIGHT : Theme.CARD);
            item.setForeground(selected ? Theme.WHITE : Theme.TEXT);
            item.setFont(Theme.font(13, Font.PLAIN));
            return item;
        };
    }

    private JPanel createFocusCard() {
        RoundedPanel card = createCard(8, 16, 8, 16);
        card.setLayout(new BorderLayout(0, 8));
        JPanel timerHolder = new JPanel(new GridBagLayout());
        timerHolder.setOpaque(false);
        timerHolder.add(focusProgress);
        card.add(timerHolder, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);
        GridBagConstraints button = new GridBagConstraints();
        button.gridy = 0;
        button.weightx = 1.0;
        button.fill = GridBagConstraints.HORIZONTAL;
        button.insets = new Insets(0, 0, 0, 12);
        buttons.add(startButton, button);
        button.gridx = 1;
        buttons.add(pauseButton, button);
        button.gridx = 2;
        button.insets = new Insets(0, 0, 0, 0);
        buttons.add(resetButton, button);
        startButton.addActionListener(this::startFocus);
        pauseButton.addActionListener(event -> pauseFocus());
        resetButton.addActionListener(event -> resetFocus());
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createSessionCard() {
        RoundedPanel card = createCard(14, 16, 14, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Session Counter");
        title.setFont(Theme.font(15, Font.BOLD));
        title.setForeground(Theme.TEXT);
        sessionNumberLabel.setFont(Theme.font(18, Font.BOLD));
        sessionNumberLabel.setForeground(Theme.SAGE);
        JLabel description = new JLabel("<html><body style='width:200px'>"
                + "Setelah empat sesi, istirahat panjang 15 menit</body></html>");
        description.setFont(Theme.font(11, Font.PLAIN));
        description.setForeground(Theme.TEXT_MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sessionNumberLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(sessionNumberLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(description);
        return card;
    }

    private JPanel createBreakCard() {
        RoundedPanel card = createCard(12, 16, 12, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Break Timer");
        title.setFont(Theme.font(15, Font.BOLD));
        title.setForeground(Theme.TEXT);
        JLabel description = new JLabel("Waktunya rehat sejenak");
        description.setFont(Theme.font(12, Font.PLAIN));
        description.setForeground(Theme.TEXT_MUTED);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        breakProgress.setAlignmentX(Component.CENTER_ALIGNMENT);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);
        breakButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        breakButton.setFont(Theme.font(11, Font.BOLD));
        breakButton.setPreferredSize(new Dimension(168, 36));
        breakButton.setMaximumSize(new Dimension(168, 36));
        breakButton.addActionListener(event -> toggleBreak());

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(breakProgress);
        card.add(Box.createVerticalStrut(12));
        card.add(description);
        card.add(Box.createVerticalStrut(12));
        card.add(breakButton);
        return card;
    }

    private JPanel createTipCard() {
        RoundedPanel card = createCard(14, 16, 14, 16);
        card.setLayout(new BorderLayout(12, 0));
        JLabel icon = new JLabel(IconFactory.icon(IconFactory.Type.LIGHTBULB, Theme.SAGE));
        icon.setPreferredSize(new Dimension(24, 24));
        card.add(icon, BorderLayout.WEST);

        JPanel copy = new JPanel(new GridBagLayout());
        copy.setOpaque(false);
        JPanel copyContent = new JPanel();
        copyContent.setOpaque(false);
        copyContent.setLayout(new BoxLayout(copyContent, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Focus tip");
        title.setFont(Theme.font(13, Font.BOLD));
        title.setForeground(Theme.TEXT);
        JLabel tip = new JLabel("<html><body style='width:180px'>"
                + "Jauhkan distraksi, fokus satu tugas.</body></html>");
        tip.setFont(Theme.font(12, Font.PLAIN));
        tip.setForeground(Theme.TEXT_MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        tip.setAlignmentX(Component.LEFT_ALIGNMENT);
        copyContent.add(title);
        copyContent.add(Box.createVerticalStrut(4));
        copyContent.add(tip);
        GridBagConstraints copyConstraints = new GridBagConstraints();
        copyConstraints.gridx = 0;
        copyConstraints.gridy = 0;
        copyConstraints.weightx = 1.0;
        copyConstraints.anchor = GridBagConstraints.WEST;
        copy.add(copyContent, copyConstraints);
        card.add(copy, BorderLayout.CENTER);
        return card;
    }

    private JPanel createHistoryCard() {
        RoundedPanel card = createCard(10, 16, 10, 16);
        card.setLayout(new BorderLayout(0, 4));
        JLabel title = new JLabel("Focus History");
        title.setFont(Theme.font(14, Font.BOLD));
        title.setForeground(Theme.TEXT);
        card.add(title, BorderLayout.NORTH);
        historyRows.setOpaque(false);
        historyRows.setLayout(new BoxLayout(historyRows, BoxLayout.Y_AXIS));
        card.add(historyRows, BorderLayout.CENTER);
        refreshHistory();
        return card;
    }

    private RoundedPanel createCard(int top, int left, int bottom, int right) {
        RoundedPanel card = new RoundedPanel();
        card.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(6, 6, 6, 6), new EmptyBorder(top, left, bottom, right)));
        return card;
    }

    private void refreshHistory() {
        historyRows.removeAll();
        List<FocusSession> completed = new ArrayList<>(appController.getFocusController().getSessions());
        completed.removeIf(session -> session.getEndTime() == null);
        completed.sort(Comparator.comparing(FocusSession::getEndTime).reversed());
        for (int index = 0; index < 3; index++) {
            if (index > 0) {
                JPanel separator = new JPanel();
                separator.setOpaque(true);
                separator.setBackground(Theme.TAN);
                separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                historyRows.add(separator);
            }
            if (index < completed.size()) {
                historyRows.add(createHistoryRow(completed.get(index)));
            } else {
                historyRows.add(createEmptyHistoryRow());
            }
        }
        historyRows.revalidate();
        historyRows.repaint();
    }

    private JPanel createHistoryRow(FocusSession session) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(5, 0, 5, 0));
        Task task = appController.getTaskController().findTaskById(session.getTaskId()).orElse(null);
        JLabel taskName = new JLabel(task == null ? "Task " + session.getTaskId() : task.getTitle());
        taskName.setFont(Theme.font(12, Font.BOLD));
        taskName.setForeground(Theme.TEXT);
        JLabel duration = new JLabel(session.getDurationMinutes() + "m");
        duration.setFont(Theme.font(11, Font.PLAIN));
        duration.setForeground(Theme.TEXT_MUTED);
        JLabel ago = new JLabel(completedAgo(session.getEndTime()), JLabel.RIGHT);
        ago.setFont(Theme.font(11, Font.PLAIN));
        ago.setForeground(Theme.TEXT_MUTED);
        JPanel taskDetails = new JPanel(new BorderLayout(8, 0));
        taskDetails.setOpaque(false);
        taskDetails.add(taskName, BorderLayout.CENTER);
        taskDetails.add(duration, BorderLayout.EAST);
        row.add(taskDetails, BorderLayout.CENTER);
        row.add(ago, BorderLayout.EAST);
        return row;
    }

    private JPanel createEmptyHistoryRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(5, 0, 5, 0));
        JLabel empty = new JLabel("Belum ada sesi fokus selesai");
        empty.setFont(Theme.font(11, Font.PLAIN));
        empty.setForeground(Theme.TEXT_MUTED);
        row.add(empty, BorderLayout.CENTER);
        return row;
    }

    private String completedAgo(LocalDateTime endTime) {
        long hours = Math.max(0, Duration.between(endTime, LocalDateTime.now()).toHours());
        return hours == 0 ? "Completed <1h ago" : "Completed " + hours + "h ago";
    }

    private void loadTasks() {
        List<Task> tasks = appController.getTaskController().getPendingTasks();
        for (Task task : tasks) {
            taskPicker.addItem(task);
        }
        taskPicker.setRenderer(taskRenderer());
    }

    private void startFocus(ActionEvent event) {
        if (taskPicker.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan tugas sebelum memulai sesi fokus.",
                    "Tidak ada tugas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (appController.getFocusController().getActiveSession() == null) {
            Task task = (Task) taskPicker.getSelectedItem();
            if (task != null) {
                appController.getFocusController().startSession(task.getId(), FOCUS_MINUTES);
            }
        }
        focusRunning = true;
        timer.start();
        refreshView();
    }

    private void pauseFocus() {
        focusRunning = false;
        updateTimerState();
    }

    private void resetFocus() {
        focusRunning = false;
        appController.getFocusController().cancelSession();
        focusSeconds = FOCUS_MINUTES * 60 - 42;
        updateTimerState();
    }

    private void toggleBreak() {
        int completed = getCompletedFocusSessions();
        activeBreakDuration = completed > 0 && completed % SESSIONS_PER_CYCLE == 0
                ? LONG_BREAK_MINUTES * 60 : SHORT_BREAK_MINUTES * 60;
        if (!breakRunning && (!breakStarted || breakSeconds <= 0)) {
            breakSeconds = activeBreakDuration;
            breakStarted = true;
        }
        breakRunning = !breakRunning;
        updateTimerState();
    }

    private void onTimerTick(ActionEvent event) {
        if (focusRunning && focusSeconds > 0) {
            focusSeconds--;
            if (focusSeconds == 0) {
                focusRunning = false;
                FocusSession active = appController.getFocusController().getActiveSession();
                if (active != null) {
                    appController.getFocusController().finishSession();
                }
                focusSeconds = FOCUS_MINUTES * 60;
                java.awt.Toolkit.getDefaultToolkit().beep();
            }
        }
        if (breakRunning && breakSeconds > 0) {
            breakSeconds--;
            if (breakSeconds == 0) {
                breakRunning = false;
                breakStarted = false;
                java.awt.Toolkit.getDefaultToolkit().beep();
            }
        }
        if (!focusRunning && !breakRunning) {
            timer.stop();
        }
        refreshView();
    }

    private void updateTimerState() {
        if (!focusRunning && !breakRunning) {
            timer.stop();
        } else {
            timer.start();
        }
        refreshView();
    }

    private void refreshView() {
        int completed = getCompletedFocusSessions();
        int current = completed % SESSIONS_PER_CYCLE + 1;
        int breakLength = completed > 0 && completed % SESSIONS_PER_CYCLE == 0
                ? LONG_BREAK_MINUTES * 60 : SHORT_BREAK_MINUTES * 60;
        if (!breakStarted && !breakRunning) {
            activeBreakDuration = breakLength;
            breakSeconds = breakLength;
        }
        focusProgress.setTimerText(formatTime(focusSeconds), "/ 25:00", "Sesi Fokus Berjalan");
        sessionNumberLabel.setText("Sesi Ke-" + current + " / " + SESSIONS_PER_CYCLE);
        breakProgress.setTimerText(formatTime(breakSeconds), "", "");
        focusProgress.setProgress(focusSeconds / (double) (FOCUS_MINUTES * 60));
        breakProgress.setProgress(breakSeconds / (double) Math.max(1, activeBreakDuration));
        startButton.setEnabled(!focusRunning && !breakRunning);
        pauseButton.setEnabled(focusRunning);
        breakButton.setText(breakRunning ? "JEDA ISTIRAHAT" : "MULAI ISTIRAHAT");
        breakButton.setEnabled(!focusRunning);
        refreshHistory();
        revalidate();
        repaint();
    }

    private int getCompletedFocusSessions() {
        return (int) appController.getFocusController().getSessions().stream()
                .filter(session -> session.getEndTime() != null)
                .count();
    }

    private static String formatTime(int seconds) {
        return String.format("%02d:%02d", Math.max(0, seconds) / 60, Math.max(0, seconds) % 60);
    }

    /** Timer ring with centered text, round-cap progress, and a visible track. */
    private static class CircularProgress extends JPanel {
        private final int diameter;
        private final int strokeWidth;
        private double progress = 1.0;
        private String mainText = "";
        private String secondaryText = "";
        private String subtitle = "";

        CircularProgress(int diameter, int strokeWidth) {
            this.diameter = diameter;
            this.strokeWidth = strokeWidth;
            setOpaque(false);
            setPreferredSize(new Dimension(diameter, diameter));
            setMinimumSize(new Dimension(diameter, diameter));
            setMaximumSize(new Dimension(diameter, diameter));
        }

        void setProgress(double progress) {
            this.progress = Math.max(0.0, Math.min(1.0, progress));
            repaint();
        }

        void setTimerText(String mainText, String secondaryText, String subtitle) {
            this.mainText = mainText;
            this.secondaryText = secondaryText;
            this.subtitle = subtitle;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            applyRenderingHints(g);
            int inset = strokeWidth / 2 + 2;
            int size = Math.max(1, Math.min(getWidth(), getHeight()) - 2 * inset);
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            g.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Theme.TAN);
            g.draw(new Arc2D.Double(x, y, size, size, 90, -360, Arc2D.OPEN));
            g.setColor(Theme.SAGE);
            g.draw(new Arc2D.Double(x, y, size, size, 90, -360 * progress, Arc2D.OPEN));
            drawCenteredTimerText(g);
            g.dispose();
        }

        private void drawCenteredTimerText(Graphics2D g) {
            Font mainFont = Theme.font(diameter >= 200 ? 40 : 22, Font.BOLD);
            Font secondaryFont = Theme.font(16, Font.PLAIN);
            Font subtitleFont = Theme.font(13, Font.PLAIN);
            g.setFont(mainFont);
            int mainWidth = g.getFontMetrics().stringWidth(mainText);
            int secondaryWidth = 0;
            if (!secondaryText.isEmpty()) {
                g.setFont(secondaryFont);
                secondaryWidth = g.getFontMetrics().stringWidth(secondaryText);
            }
            boolean inline = !secondaryText.isEmpty()
                    && mainWidth + secondaryWidth + 4 <= diameter * 0.70;
            int lineGap = 2;
            int subtitleGap = 8;
            int mainHeight = g.getFontMetrics(mainFont).getHeight();
            int secondaryHeight = inline || secondaryText.isEmpty()
                    ? 0 : g.getFontMetrics(secondaryFont).getHeight();
            int subtitleHeight = subtitle.isEmpty() ? 0 : g.getFontMetrics(subtitleFont).getHeight();
            int totalHeight = mainHeight + (inline ? 0 : secondaryHeight) + subtitleHeight
                    + (inline || secondaryText.isEmpty() ? 0 : lineGap)
                    + (subtitle.isEmpty() ? 0 : subtitleGap);
            int top = (getHeight() - totalHeight) / 2;
            int baseline = top + g.getFontMetrics(mainFont).getAscent();
            g.setColor(Theme.TEXT);
            g.setFont(mainFont);
            if (inline) {
                int combinedWidth = mainWidth + secondaryWidth + 4;
                int startX = (getWidth() - combinedWidth) / 2;
                g.drawString(mainText, startX, baseline);
                g.setFont(secondaryFont);
                int secondaryBaseline = baseline + g.getFontMetrics(mainFont).getAscent()
                        - g.getFontMetrics(secondaryFont).getAscent();
                g.drawString(secondaryText, startX + mainWidth + 4, secondaryBaseline);
            } else {
                g.drawString(mainText, (getWidth() - mainWidth) / 2, baseline);
                if (!secondaryText.isEmpty()) {
                    g.setFont(secondaryFont);
                    int secondaryBaseline = top + mainHeight + lineGap
                            + g.getFontMetrics(secondaryFont).getAscent();
                    g.drawString(secondaryText,
                            (getWidth() - g.getFontMetrics().stringWidth(secondaryText)) / 2,
                            secondaryBaseline);
                }
            }
            if (!subtitle.isEmpty()) {
                g.setFont(subtitleFont);
                g.setColor(Theme.TEXT_MUTED);
                int subtitleBaseline = top + mainHeight
                        + (inline || secondaryText.isEmpty() ? 0 : secondaryHeight + lineGap)
                        + subtitleGap + g.getFontMetrics().getAscent();
                g.drawString(subtitle, (getWidth() - g.getFontMetrics().stringWidth(subtitle)) / 2,
                        subtitleBaseline);
            }
        }
    }

    private static void applyRenderingHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private static class DropdownArrowIcon implements javax.swing.Icon {
        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            applyRenderingHints(g);
            g.setColor(Theme.SAGE);
            int centerX = x + getIconWidth() / 2;
            int centerY = y + getIconHeight() / 2;
            int[] xPoints = {centerX - 4, centerX + 4, centerX};
            int[] yPoints = {centerY - 2, centerY - 2, centerY + 3};
            g.fillPolygon(xPoints, yPoints, 3);
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 12;
        }
    }

    /** Rounded, hand-painted control button with disabled and outline states. */
    private static class RoundedButton extends JButton {
        private final Color baseColor;
        private final Color textColor;
        private final boolean outline;

        RoundedButton(String text, Color background, Color foreground, boolean outline) {
            super(text);
            baseColor = background;
            textColor = foreground;
            this.outline = outline;
            setFont(Theme.font(12, Font.BOLD));
            setForeground(textColor);
            setBorder(new EmptyBorder(8, 10, 8, 10));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (text.equals("START") || text.equals("PAUSE") || text.equals("RESET")) {
                setPreferredSize(new Dimension(100, 36));
                setMinimumSize(new Dimension(72, 36));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            applyRenderingHints(g);
            boolean enabled = isEnabled();
            Color fill = baseColor;
            Color foreground = textColor;
            if (!enabled) {
                fill = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 95);
                foreground = new Color(Theme.TEXT_MUTED.getRed(), Theme.TEXT_MUTED.getGreen(),
                        Theme.TEXT_MUTED.getBlue(), 180);
            } else if (getModel().isRollover()) {
                fill = baseColor.darker();
            }
            if (outline) {
                g.setColor(enabled ? Theme.CARD : Theme.BG_APP);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g.setColor(enabled ? Theme.RED : Theme.RED.brighter());
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            } else {
                g.setColor(fill);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            String text = getText();
            Icon icon = getIcon();
            Font font = getFont();
            g.setFont(font);
            int textWidth = text == null ? 0 : g.getFontMetrics().stringWidth(text);
            int iconWidth = icon == null ? 0 : icon.getIconWidth();
            int gap = iconWidth > 0 && textWidth > 0 ? getIconTextGap() : 0;
            int totalWidth = iconWidth + gap + textWidth;
            int x = Math.max(8, (getWidth() - totalWidth) / 2);
            int centerY = getHeight() / 2;
            if (icon != null) {
                icon.paintIcon(this, g, x, centerY - icon.getIconHeight() / 2);
                x += iconWidth + gap;
            }
            if (textWidth > 0) {
                g.setColor(foreground);
                g.drawString(text, x, centerY + (g.getFontMetrics().getAscent()
                        - g.getFontMetrics().getDescent()) / 2);
            }
            g.dispose();
        }
    }
}
