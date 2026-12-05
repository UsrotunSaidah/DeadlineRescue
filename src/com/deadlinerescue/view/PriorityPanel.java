package com.deadlinerescue.view;

import com.deadlinerescue.controller.AppController;
import com.deadlinerescue.controller.PriorityController;
import com.deadlinerescue.controller.PriorityController.Level;
import com.deadlinerescue.controller.PriorityController.Ranked;
import com.deadlinerescue.model.Task;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Priority Center: ranks pending tasks by score and recommends what to work on next. */
public class PriorityPanel extends JPanel {
    private static final Color HIGH_COLOR = new Color(0xC0504D);
    private static final Color IMPORTANT_COLOR = new Color(0xE08A3C);
    private static final Color NEXT_COLOR = new Color(0xE2B53F);
    private static final Color LATER_COLOR = new Color(0x8A8578);
    private static final int W_RANK = 76;
    private static final int W_SCORE = 54;
    private static final int W_LEVEL = 132;
    private static final int W_RECOMMENDATION = 150;

    private final AppController appController;
    private final Consumer<String> pageListener;
    private final Consumer<Task> taskOpener;
    private final ScrollContent content = new ScrollContent();

    public PriorityPanel(AppController appController) {
        this(appController, page -> { }, task -> { });
    }

    public PriorityPanel(AppController appController, Consumer<String> pageListener, Consumer<Task> taskOpener) {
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
        JLabel title = new JLabel("PRIORITY CENTER");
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

    /** Recomputes scores and rebuilds the whole page. */
    public void refresh() {
        content.removeAll();
        LocalDateTime now = LocalDateTime.now();
        PriorityController priority = appController.getPriorityController();
        List<Ranked> ranking = priority.getRanking(now);

        JPanel body = new JPanel(new StackLayout(0));
        body.setOpaque(false);
        body.add(createFactorsBar());
        body.add(LayoutUtil.gap(12));
        body.add(heading("Priority Ranking"));
        body.add(LayoutUtil.gap(6));
        if (ranking.isEmpty()) {
            body.add(emptyState(), StackLayout.FILL);
        } else {
            body.add(createColumnHeader());
            for (Ranked ranked : ranking) {
                body.add(createRankingRow(ranked));
            }
            body.add(LayoutUtil.gap(8));
            body.add(createBottomPanels(priority, ranking, now), StackLayout.FILL);
        }
        content.add(body, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel createFactorsBar() {
        RoundedPanel bar = new RoundedPanel(Theme.CARD, 10);
        bar.setLayout(new BorderLayout());
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel label = new JLabel("Factors considered: Deadline, Importance, Difficulty, Estimated Duration, Progress");
        label.setFont(Theme.font(12, Font.PLAIN));
        label.setForeground(Theme.TEXT);
        bar.add(label, BorderLayout.CENTER);
        return bar;
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(16, Font.BOLD));
        label.setForeground(Theme.TEXT);
        return label;
    }

    private JPanel emptyState() {
        RoundedPanel card = new RoundedPanel(Theme.CARD, 14);
        card.setLayout(new BorderLayout());
        JLabel message = new JLabel("Semua tugas sudah selesai. Tidak ada pekerjaan yang perlu diprioritaskan.",
                SwingConstants.CENTER);
        message.setFont(Theme.font(14, Font.PLAIN));
        message.setForeground(Theme.TEXT_MUTED);
        card.add(message, BorderLayout.CENTER);
        return card;
    }

    // ---- ranking table -------------------------------------------------------------------

    private JPanel createColumnHeader() {
        JPanel header = new JPanel(new GridBagLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 16, 0, 16));
        fillRow(header,
                mutedLabel(""),
                mutedLabel("Pekerjaan"),
                centered(mutedLabel("Skor")),
                mutedLabel(""),
                mutedLabel("Rekomendasi"));
        return header;
    }

    private JPanel createRankingRow(Ranked ranked) {
        RoundedPanel card = new RoundedPanel(Theme.CARD, 10);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(9, 22, 9, 22));

        Color color = colorFor(ranked.level());
        JLabel number = new JLabel(ranked.rank() + ".");
        number.setFont(Theme.font(15, Font.PLAIN));
        number.setForeground(Theme.TEXT);
        JPanel rank = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rank.setOpaque(false);
        rank.add(number);
        rank.add(new RankBadge(ranked.rank(), color));

        JLabel name = new JLabel(ranked.task().getTitle());
        name.setFont(Theme.font(15, Font.PLAIN));
        name.setForeground(Theme.TEXT);

        JLabel score = new JLabel(String.valueOf(ranked.score()), SwingConstants.CENTER);
        score.setFont(Theme.font(16, Font.BOLD));
        score.setForeground(Theme.TEXT);

        JLabel recommendation = new JLabel(ranked.level().getRecommendation());
        recommendation.setFont(Theme.font(14, Font.PLAIN));
        recommendation.setForeground(Theme.TEXT);

        fillRow(card, rank, name, score, new LevelPill(ranked.level(), color), recommendation);
        makeClickable(card, ranked.task());
        return card;
    }

    /** Lays out five cells with identical column widths so header and rows line up. */
    private void fillRow(JPanel row, Component rank, Component name, Component score, Component level,
                         Component recommendation) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        row.add(fixed(rank, W_RANK), c);
        c.gridx = 1;
        c.weightx = 1.0;
        JPanel nameCell = new JPanel(new BorderLayout());
        nameCell.setOpaque(false);
        nameCell.add(name, BorderLayout.CENTER);
        nameCell.setPreferredSize(new Dimension(170, Math.max(28, name.getPreferredSize().height)));
        nameCell.setMinimumSize(new Dimension(60, 28));
        row.add(nameCell, c);
        c.gridx = 2;
        c.weightx = 0;
        row.add(fixed(score, W_SCORE), c);
        c.gridx = 3;
        row.add(fixed(level, W_LEVEL), c);
        c.gridx = 4;
        row.add(fixed(recommendation, W_RECOMMENDATION), c);
    }

    private JPanel fixed(Component component, int width) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setOpaque(false);
        cell.add(component, BorderLayout.CENTER);
        cell.setPreferredSize(new Dimension(width, Math.max(28, component.getPreferredSize().height)));
        cell.setMinimumSize(new Dimension(width, 28));
        return cell;
    }

    private JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(12, Font.PLAIN));
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    private JLabel centered(JLabel label) {
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    // ---- urgent + recommended panels -----------------------------------------------------

    private JPanel createBottomPanels(PriorityController priority, List<Ranked> ranking, LocalDateTime now) {
        JPanel panels = new JPanel(new BorderLayout(10, 0));
        panels.setOpaque(false);
        panels.add(LayoutUtil.fixedWidth(createUrgentCard(priority, now), 215), BorderLayout.WEST);
        panels.add(createRecommendedCard(ranking, now), BorderLayout.CENTER);
        return panels;
    }

    private JPanel createUrgentCard(PriorityController priority, LocalDateTime now) {
        RoundedPanel card = new RoundedPanel(Theme.CARD, 14);
        card.setLayout(new StackLayout(6));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        card.add(heading("Urgent Tasks"));
        card.add(mutedLabel("Deadlines"));
        List<Task> urgent = priority.getUrgentTasks(now);
        if (urgent.isEmpty()) {
            card.add(mutedLabel("Tidak ada deadline yang mendesak."));
        }
        for (Task task : urgent.stream().limit(4).toList()) {
            JPanel item = new JPanel(new StackLayout(0));
            item.setBackground(Theme.BG_APP);
            item.setBorder(new EmptyBorder(7, 10, 7, 10));
            JLabel title = new JLabel(task.getTitle());
            title.setFont(Theme.font(13, Font.BOLD));
            title.setForeground(Theme.TEXT);
            item.add(title);
            item.add(dueLabel(task, now));
            makeClickable(item, task);
            card.add(item);
        }
        card.add(filler(), StackLayout.FILL);
        return card;
    }

    private JPanel createRecommendedCard(List<Ranked> ranking, LocalDateTime now) {
        RoundedPanel card = new RoundedPanel(Theme.CARD, 14);
        card.setLayout(new StackLayout(6));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        card.add(heading("Recommended Tasks"));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 8, 0, 8));
        header.add(mutedLabel("Pekerjaan"), BorderLayout.CENTER);
        JPanel headerRight = new JPanel(new BorderLayout());
        headerRight.setOpaque(false);
        headerRight.add(fixed(centered(mutedLabel("Skor")), 48), BorderLayout.WEST);
        headerRight.add(fixed(mutedLabel("Reason for Recommendation"), 200), BorderLayout.CENTER);
        header.add(headerRight, BorderLayout.EAST);
        card.add(header);

        for (Ranked ranked : ranking.stream().limit(3).toList()) {
            card.add(createRecommendedRow(ranked, now, ranked.rank() == 1));
        }
        card.add(filler(), StackLayout.FILL);
        return card;
    }

    private JPanel createRecommendedRow(Ranked ranked, LocalDateTime now, boolean highlighted) {
        JPanel item = new JPanel(new BorderLayout(6, 0));
        item.setBackground(highlighted ? new Color(0xEDE6D3) : Theme.BG_APP);
        item.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel rank = new JLabel(ranked.rank() + ".");
        rank.setFont(Theme.font(14, Font.BOLD));
        rank.setForeground(colorFor(ranked.level()));
        rank.setVerticalAlignment(SwingConstants.TOP);
        JLabel title = new JLabel(ranked.task().getTitle());
        title.setFont(Theme.font(14, Font.PLAIN));
        title.setForeground(Theme.TEXT);
        JPanel nameText = new JPanel(new StackLayout(0));
        nameText.setOpaque(false);
        nameText.add(title);
        nameText.add(dueLabel(ranked.task(), now));
        JPanel name = new JPanel(new BorderLayout(6, 0));
        name.setOpaque(false);
        name.add(rank, BorderLayout.WEST);
        name.add(nameText, BorderLayout.CENTER);
        name.setPreferredSize(new Dimension(150, name.getPreferredSize().height));
        name.setMinimumSize(new Dimension(90, 0));
        item.add(name, BorderLayout.CENTER);

        JLabel score = new JLabel(String.valueOf(ranked.score()), SwingConstants.CENTER);
        score.setFont(Theme.font(15, Font.BOLD));
        score.setForeground(Theme.TEXT);
        score.setVerticalAlignment(SwingConstants.TOP);

        JPanel reason = new JPanel(new StackLayout(6));
        reason.setOpaque(false);
        reason.add(new WrappedText(ranked.reason(), Theme.font(12, Font.PLAIN), Theme.TEXT, 190));
        if (highlighted) {
            ActionButton start = new ActionButton("View Details & Start", Theme.SAGE, Theme.WHITE, false);
            start.setFont(Theme.font(11, Font.BOLD));
            start.setPreferredSize(new Dimension(150, 28));
            start.addActionListener(event -> taskOpener.accept(ranked.task()));
            JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            buttonRow.setOpaque(false);
            buttonRow.add(start);
            reason.add(buttonRow);
        }
        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(LayoutUtil.fixedWidth(score, 48), BorderLayout.WEST);
        right.add(LayoutUtil.fixedWidth(reason, 200), BorderLayout.CENTER);
        item.add(right, BorderLayout.EAST);
        makeClickable(item, ranked.task());
        return item;
    }

    private JLabel dueLabel(Task task, LocalDateTime now) {
        double hours = PriorityController.hoursLeft(task, now);
        JLabel label = new JLabel(PriorityController.dueLabel(task, now));
        label.setFont(Theme.font(12, Font.PLAIN));
        label.setForeground(hours < 12 ? Theme.RED : Theme.TEXT_MUTED);
        return label;
    }

    private JPanel filler() {
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        return filler;
    }

    private void makeClickable(JComponent component, Task task) {
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                taskOpener.accept(task);
            }
        });
    }

    static Color colorFor(Level level) {
        switch (level) {
            case HIGH:
                return HIGH_COLOR;
            case IMPORTANT:
                return IMPORTANT_COLOR;
            case NEXT:
                return NEXT_COLOR;
            default:
                return LATER_COLOR;
        }
    }

    // ---- small painted components --------------------------------------------------------

    private static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
    }

    /** Filled circle holding the rank number. */
    private static class RankBadge extends JComponent {
        private final int rank;
        private final Color color;

        RankBadge(int rank, Color color) {
            this.rank = rank;
            this.color = color;
            setPreferredSize(new Dimension(24, 24));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            hints(g);
            g.setColor(color);
            g.fill(new Ellipse2D.Double(0, 0, 23, 23));
            g.setColor(Theme.WHITE);
            g.setFont(Theme.font(12, Font.BOLD));
            String text = String.valueOf(rank);
            int x = (24 - g.getFontMetrics().stringWidth(text)) / 2;
            int y = (24 + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2 - 1;
            g.drawString(text, x, y);
            g.dispose();
        }
    }

    /** Rounded label such as "High Priority" with a tiny level icon. */
    private static class LevelPill extends JComponent {
        private final Level level;
        private final Color color;

        LevelPill(Level level, Color color) {
            this.level = level;
            this.color = color;
            setPreferredSize(new Dimension(W_LEVEL - 10, 24));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            hints(g);
            int height = 24;
            int width = Math.min(getWidth(), W_LEVEL - 10);
            g.setColor(color);
            g.fillRoundRect(0, 0, width, height, 12, 12);
            g.setColor(Theme.WHITE);
            drawIcon(g, 9, 6);
            g.setFont(Theme.font(11, Font.BOLD));
            g.drawString(level.getLabel(), 26,
                    (height + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2);
            g.dispose();
        }

        private void drawIcon(Graphics2D g, int x, int y) {
            Path2D shape = new Path2D.Double();
            switch (level) {
                case HIGH: // crown
                    shape.moveTo(x, y + 11);
                    shape.lineTo(x, y + 3);
                    shape.lineTo(x + 3.5, y + 7);
                    shape.lineTo(x + 6.5, y);
                    shape.lineTo(x + 9.5, y + 7);
                    shape.lineTo(x + 13, y + 3);
                    shape.lineTo(x + 13, y + 11);
                    shape.closePath();
                    g.fill(shape);
                    break;
                case IMPORTANT: // star
                    for (int i = 0; i < 10; i++) {
                        double radius = i % 2 == 0 ? 6.5 : 2.8;
                        double angle = -Math.PI / 2 + i * Math.PI / 5;
                        double px = x + 6.5 + radius * Math.cos(angle);
                        double py = y + 6 + radius * Math.sin(angle);
                        if (i == 0) {
                            shape.moveTo(px, py);
                        } else {
                            shape.lineTo(px, py);
                        }
                    }
                    shape.closePath();
                    g.fill(shape);
                    break;
                case NEXT: // play triangle
                    shape.moveTo(x + 2, y);
                    shape.lineTo(x + 12, y + 6);
                    shape.lineTo(x + 2, y + 12);
                    shape.closePath();
                    g.fill(shape);
                    break;
                default: // clock
                    g.setStroke(new java.awt.BasicStroke(1.5f));
                    g.draw(new Ellipse2D.Double(x, y, 12, 12));
                    g.drawLine(x + 6, y + 6, x + 6, y + 3);
                    g.drawLine(x + 6, y + 6, x + 9, y + 6);
                    break;
            }
        }
    }
}
