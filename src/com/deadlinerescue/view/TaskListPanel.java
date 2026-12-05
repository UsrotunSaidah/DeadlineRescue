package com.deadlinerescue.view;

import com.deadlinerescue.controller.AppController;
import com.deadlinerescue.controller.PriorityController;
import com.deadlinerescue.model.Task;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Task list: shows every task; clicking a row opens its Task Detail page. */
public class TaskListPanel extends JPanel {
    private static final int W_STATUS = 110;
    private static final int W_PROGRESS = 80;
    private static final int W_SCORE = 60;
    private static final int W_EDIT = 64;

    private final AppController appController;
    private final Consumer<String> pageListener;
    private final Consumer<Task> taskOpener;
    private final ScrollContent content = new ScrollContent();

    public TaskListPanel(AppController appController, Consumer<String> pageListener, Consumer<Task> taskOpener) {
        this.appController = appController;
        this.pageListener = pageListener;
        this.taskOpener = taskOpener;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_APP);
        add(createHeader(), BorderLayout.NORTH);

        content.setLayout(new BorderLayout());
        content.setBackground(Theme.BG_APP);
        content.setBorder(new EmptyBorder(14, 24, 16, 24));
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG_APP);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refresh();
            }
        });
        refresh();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER_BAR);
        header.setBorder(new EmptyBorder(12, 24, 12, 24));
        JLabel title = new JLabel("TASKS");
        title.setFont(Theme.font(20, Font.BOLD));
        title.setForeground(Theme.TEXT);
        header.add(title, BorderLayout.WEST);

        JButton reminderSettings = new ActionButton("Reminder Settings", Theme.CARD, Theme.TEXT, false);
        reminderSettings.setIcon(IconFactory.icon(IconFactory.Type.SETTINGS, Theme.TEXT));
        reminderSettings.setIconTextGap(8);
        reminderSettings.addActionListener(event -> pageListener.accept("notifications"));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(reminderSettings);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    /** Rebuilds the list (pending tasks first by deadline, completed ones last). */
    public void refresh() {
        content.removeAll();
        LocalDateTime now = LocalDateTime.now();
        List<Task> tasks = appController.getTaskController().getTasks().stream()
                .sorted(Comparator.comparing(Task::isCompleted)
                        .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        JPanel body = new JPanel(new StackLayout(0));
        body.setOpaque(false);
        JLabel heading = new JLabel("Daftar Tugas (" + tasks.size() + ")");
        heading.setFont(Theme.font(16, Font.BOLD));
        heading.setForeground(Theme.TEXT);
        JLabel hint = new JLabel("Klik tugas untuk melihat detail, atau tombol Edit untuk mengubahnya.");
        hint.setFont(Theme.font(12, Font.PLAIN));
        hint.setForeground(Theme.TEXT_MUTED);
        JPanel titles = new JPanel(new StackLayout(4));
        titles.setOpaque(false);
        titles.add(heading);
        titles.add(hint);
        ActionButton add = new ActionButton("+ Tambah Task", Theme.SAGE, Theme.WHITE, false);
        add.addActionListener(event -> {
            if (TaskEditDialog.show(this, appController, null) != null) {
                refresh();
            }
        });
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.CENTER);
        top.add(add, BorderLayout.EAST);
        body.add(top);
        body.add(LayoutUtil.gap(10));

        if (tasks.isEmpty()) {
            JLabel empty = new JLabel("Belum ada tugas.", SwingConstants.CENTER);
            empty.setFont(Theme.font(14, Font.PLAIN));
            empty.setForeground(Theme.TEXT_MUTED);
            body.add(empty, StackLayout.FILL);
        } else {
            body.add(createColumnHeader());
            for (Task task : tasks) {
                body.add(createRow(task, now));
            }
            body.add(new JPanel() {
                {
                    setOpaque(false);
                }
            }, StackLayout.FILL);
        }
        content.add(body, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel createColumnHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 16, 2, 16));
        header.add(muted("Tugas", SwingConstants.LEFT), BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(8, 0));
        right.setOpaque(false);
        right.add(rightCells(muted("Status", SwingConstants.LEFT), muted("Progress", SwingConstants.CENTER),
                muted("Skor", SwingConstants.CENTER)), BorderLayout.CENTER);
        JPanel editSpacer = new JPanel();
        editSpacer.setOpaque(false);
        right.add(LayoutUtil.fixedWidth(editSpacer, W_EDIT), BorderLayout.EAST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createRow(Task task, LocalDateTime now) {
        PriorityController priority = appController.getPriorityController();
        RoundedPanel row = new RoundedPanel(Theme.CARD, 10);
        row.setLayout(new BorderLayout(8, 0));
        row.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel(task.getTitle());
        title.setFont(Theme.font(14, Font.BOLD));
        title.setForeground(task.isCompleted() ? Theme.TEXT_MUTED : Theme.TEXT);
        String project = task.getProject().isEmpty() ? "" : task.getProject() + "  \u2022  ";
        JLabel info = new JLabel(project + (task.isCompleted() ? "Selesai" : PriorityController.dueLabel(task, now)));
        info.setFont(Theme.font(12, Font.PLAIN));
        boolean critical = !task.isCompleted() && PriorityController.hoursLeft(task, now) < 12;
        info.setForeground(critical ? Theme.RED : Theme.TEXT_MUTED);
        JPanel name = new JPanel(new StackLayout(2));
        name.setOpaque(false);
        name.add(title);
        name.add(info);
        row.add(name, BorderLayout.CENTER);

        JLabel status = new JLabel(task.getStatus().getLabel());
        status.setFont(Theme.font(12, Font.BOLD));
        status.setForeground(statusColor(task.getStatus()));
        JLabel progress = new JLabel(task.getProgressPercent() + "%", SwingConstants.CENTER);
        progress.setFont(Theme.font(13, Font.PLAIN));
        progress.setForeground(Theme.TEXT);
        JLabel score = new JLabel(task.isCompleted() ? "-" : String.valueOf(priority.calculateScore(task, now)),
                SwingConstants.CENTER);
        score.setFont(Theme.font(14, Font.BOLD));
        score.setForeground(Theme.TEXT);
        ActionButton edit = new ActionButton("Edit", Theme.TAN, Theme.TEXT, false);
        edit.setPreferredSize(new Dimension(W_EDIT, 30));
        edit.addActionListener(event -> {
            if (TaskEditDialog.show(this, appController, task) != null) {
                refresh();
            }
        });
        JPanel editHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        editHolder.setOpaque(false);
        editHolder.add(edit);
        JPanel right = new JPanel(new BorderLayout(8, 0));
        right.setOpaque(false);
        right.add(rightCells(status, progress, score), BorderLayout.CENTER);
        right.add(LayoutUtil.fixedWidth(editHolder, W_EDIT), BorderLayout.EAST);
        row.add(right, BorderLayout.EAST);

        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                taskOpener.accept(task);
            }
        });
        return row;
    }

    private JPanel rightCells(JLabel status, JLabel progress, JLabel score) {
        JPanel cells = new JPanel(new BorderLayout());
        cells.setOpaque(false);
        cells.add(LayoutUtil.fixedWidth(status, W_STATUS), BorderLayout.WEST);
        JPanel rest = new JPanel(new BorderLayout());
        rest.setOpaque(false);
        rest.add(LayoutUtil.fixedWidth(progress, W_PROGRESS), BorderLayout.WEST);
        rest.add(LayoutUtil.fixedWidth(score, W_SCORE), BorderLayout.CENTER);
        cells.add(rest, BorderLayout.CENTER);
        return cells;
    }

    private JLabel muted(String text, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.setFont(Theme.font(12, Font.PLAIN));
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    private Color statusColor(Task.Status status) {
        switch (status) {
            case IN_PROGRESS:
                return Theme.SAGE;
            case COMPLETED:
                return new Color(0x4B8A55);
            case ON_HOLD:
                return new Color(0xB97534);
            case OVERDUE:
                return Theme.RED;
            default:
                return Theme.TEXT_MUTED;
        }
    }
}
