package rescue.util;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.*;
import java.time.format.*;
import java.util.Locale;
import static rescue.util.FontManager.Face.*;
public final class AppTheme {
    private AppTheme() {}
    public static final Color BG = c(0xF4F6F9), WHITE = Color.WHITE, NAVY = c(0x0F172A), BLUE = c(0x2563EB),
        SKY = c(0x60A5FA), TINT = c(0xEFF6FF), TEXT = NAVY, MUTED = c(0x64748B), BORDER = c(0xE2E8F0),
        RED = c(0xDC2626), AMBER = c(0xD97706), GREEN = c(0x15803D);
    public static Color c(int rgb) { return new Color(rgb);
    }
    public static Graphics2D smooth(Graphics graphics) {
        Graphics2D g = (Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }
    public static JLabel label(String text, FontManager.Face face, int size, Color color) {
        JLabel l = new JLabel(text);
        l.putClientProperty("html.disable", true);
        l.setFont(FontManager.font(face, size));
        l.setForeground(color);
        return l;
    }
    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }
    public static EmptyBorder pad(int v, int h) { return new EmptyBorder(v, h, v, h);
    }
    public static JPanel grid(int cols, int gap) { return panel(new GridLayout(0, cols, gap, gap));
    }
    public static JPanel row(int gap) { return panel(new FlowLayout(FlowLayout.LEFT, gap, 0));
    }
    public static String duration(int minutes) {
        if (minutes<60) return minutes+"m";
        return minutes/60+"h"+(minutes%60==0 ? "" : " "+minutes%60+"m");
    }
    public static String date(LocalDate date, String pattern) {
        return date.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH));
    }
    public static String countdown(LocalDateTime now, LocalDateTime due) {
        long minutes = Duration.between(now, due).abs().toMinutes();
        String span = minutes>=1440 ? minutes/1440+"d" : minutes>=60 ? minutes/60+"h" : minutes+"m";
        return due.isBefore(now) ? span+" overdue" : minutes==0 ? "Due now" : "Due in "+span;
    }
    public static JLabel muted(String text) { return label(text, BODY, 13, MUTED);
    }
    public static JPanel stack() {
        JPanel p = panel(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }
    public static void line(JPanel parent, JComponent child) {
        child.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(child);
        parent.add(Box.createVerticalStrut(8));
    }
}
