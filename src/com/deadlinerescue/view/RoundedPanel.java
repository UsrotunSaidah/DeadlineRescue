package com.deadlinerescue.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** JPanel with a softly rounded background and subtle shadow. */
public class RoundedPanel extends JPanel {
    private final Color fillColor;
    private final int radius;

    public RoundedPanel() {
        this(Theme.CARD, 14);
    }

    public RoundedPanel(Color fillColor, int radius) {
        this.fillColor = fillColor;
        this.radius = radius;
        setOpaque(false);
        setBorder(new EmptyBorder(6, 6, 6, 6));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int x = 6;
        int y = 6;
        int width = getWidth() - 12;
        int height = getHeight() - 12;
        g.setColor(Theme.SHADOW_SOFT_1);
        g.fillRoundRect(x, y + 4, width, height, radius, radius);
        g.setColor(Theme.SHADOW_SOFT_2);
        g.fillRoundRect(x, y + 3, width, height, radius, radius);
        g.setColor(Theme.SHADOW_SOFT_3);
        g.fillRoundRect(x, y + 2, width, height, radius, radius);
        g.setColor(Theme.SHADOW_SOFT_4);
        g.fillRoundRect(x, y + 1, width, height, radius, radius);
        g.setColor(fillColor);
        g.fillRoundRect(x, y, width, height, radius, radius);
        g.dispose();
    }
}
