package com.deadlinerescue.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** One notification row, showing its category, message, timestamp, and read state. */
public final class NotificationItemPanel extends RoundedPanel {
    NotificationItemPanel(NotificationPanel.NotificationEntry notification) {
        super(notification.isRead() ? lighten(notification.category.background()) : notification.category.background(), 8);
        setLayout(new BorderLayout(12, 0));
        setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new EmptyBorder(6, 6, 6, 6), new EmptyBorder(8, 12, 8, 12)));
        setPreferredSize(new Dimension(700, 64));
        setMinimumSize(new Dimension(0, 64));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        CategoryIcon icon = new CategoryIcon(notification.category);
        JPanel iconHolder = new JPanel(new BorderLayout());
        iconHolder.setOpaque(false);
        iconHolder.setPreferredSize(new Dimension(36, 36));
        iconHolder.add(icon, BorderLayout.CENTER);
        add(iconHolder, BorderLayout.WEST);

        JPanel text = new JPanel(new BorderLayout(0, 3));
        text.setOpaque(false);
        JLabel title = new JLabel("<html><b><span style='color:" + toHex(notification.category.labelColor())
                + ";'>[" + notification.category.label + "]</span> " + notification.title + "</b></html>");
        title.setFont(Theme.font(14, Font.BOLD));
        title.setForeground(Theme.TEXT);
        JLabel description = new JLabel(notification.description);
        description.setFont(Theme.font(13, Font.PLAIN));
        description.setForeground(Theme.TEXT_MUTED);
        text.add(title, BorderLayout.NORTH);
        text.add(description, BorderLayout.CENTER);
        add(text, BorderLayout.CENTER);

        JPanel metadata = new JPanel(new BorderLayout(0, 3));
        metadata.setOpaque(false);
        metadata.setPreferredSize(new Dimension(140, 38));
        JPanel state = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        state.setOpaque(false);
        if (!notification.isRead()) {
            JLabel unreadDot = new JLabel(IconFactory.icon(IconFactory.Type.DOT, Theme.NOTIF_UNREAD));
            JLabel unread = new JLabel("Unread");
            unread.setFont(Theme.font(11, Font.BOLD));
            unread.setForeground(Theme.NOTIF_UNREAD);
            state.add(unreadDot);
            state.add(unread);
        } else {
            JLabel readDot = new JLabel(IconFactory.icon(IconFactory.Type.DOT, Theme.NOTIF_READ));
            state.add(readDot);
        }
        JLabel time = new JLabel(notification.time, SwingConstants.RIGHT);
        time.setFont(Theme.font(11, Font.PLAIN));
        time.setForeground(Theme.TEXT_MUTED);
        metadata.add(state, BorderLayout.NORTH);
        metadata.add(time, BorderLayout.SOUTH);
        add(metadata, BorderLayout.EAST);
    }

    private static Color lighten(Color color) {
        return new Color((color.getRed() + 255) / 2, (color.getGreen() + 255) / 2,
                (color.getBlue() + 255) / 2);
    }

    private static String toHex(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static final class CategoryIcon extends JComponent {
        private final NotificationPanel.Category category;

        CategoryIcon(NotificationPanel.Category category) {
            this.category = category;
            setPreferredSize(new Dimension(32, 32));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int diameter = Math.min(getWidth(), getHeight()) - 2;
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            g.setColor(category.iconColor());
            g.fillOval(x, y, diameter, diameter);
            g.setColor(Theme.WHITE);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (category == NotificationPanel.Category.OVERDUE) {
                g.drawLine(getWidth() / 2, y + 7, getWidth() / 2, y + 17);
                g.fillOval(getWidth() / 2 - 1, y + 21, 3, 3);
            } else if (category == NotificationPanel.Category.COMPLETED) {
                g.drawLine(x + 8, y + 16, x + 13, y + 21);
                g.drawLine(x + 13, y + 21, x + 23, y + 10);
            }
            g.dispose();
        }
    }
}
