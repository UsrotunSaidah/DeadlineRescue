package rescue.components;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import static rescue.util.AppTheme.*;
/** Original outline pictograms, drawn on a 24-unit grid. */
public record Glyph(String name, Color ink, int size) implements Icon {
    public int getIconWidth() {
        return size;
    }
    public int getIconHeight() {
        return size;
    }
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = smooth(graphics);
        g.translate(x, y);
        g.scale(size/24.0, size/24.0);
        g.setColor(ink);
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "grid" -> { for (int i:new int[]{3, 13}) for (int j:new int[]{3, 13}) g.drawRoundRect(i, j, 7, 7, 2, 2);
            }
            case "chart" -> { g.drawLine(4, 20, 20, 20);
                g.drawLine(6, 16, 6, 11);
                g.drawLine(12, 16, 12, 4);
                g.drawLine(18, 16, 18, 8);
            }
            case "check" -> {g.drawOval(3, 3, 18, 18);
                path(g, 7, 12, 10, 15, 17, 8);
            }
            case "clock" -> {g.drawOval(3, 3, 18, 18);
                path(g, 12, 6, 12, 12, 16, 14);
            }
            case "calendar" -> {g.drawRoundRect(3, 5, 18, 16, 3, 3);
                g.drawLine(3, 10, 21, 10);
                g.drawLine(7, 3, 7, 7);
                g.drawLine(17, 3, 17, 7);
            }
            case "alert" -> {path(g, 12, 3, 22, 20, 2, 20, 12, 3);
                g.drawLine(12, 9, 12, 13);
                g.fillOval(11, 16, 2, 2);
            }
            case "add" -> {g.drawLine(12, 5, 12, 19);
                g.drawLine(5, 12, 19, 12);
            }
            case "play" -> path(g, 7, 4, 20, 12, 7, 20, 7, 4);
            case "bolt" -> path(g, 14, 2, 4, 14, 11, 14, 9, 22, 21, 9, 13, 9, 14, 2);
            case "tasks" -> {for (int j:new int[]{6, 12, 18}) {
                    g.drawLine(9, j, 20, j);
                    g.fillOval(3, j-1, 3, 3);
                }}
            default -> path(g, 5, 12, 19, 12, 14, 7, 19, 12, 14, 17);
        }
        g.dispose();
    }
    private static void path(Graphics2D g, int... pts) {
        Path2D p = new Path2D.Double();
        p.moveTo(pts[0], pts[1]);
        for (int i = 2;i<pts.length;i+=2) p.lineTo(pts[i], pts[i+1]);
        g.draw(p);
    }
}
