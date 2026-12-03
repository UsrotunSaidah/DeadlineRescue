package rescue.components;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.*;
import java.util.*;
import javax.swing.*;
import rescue.util.FontManager;
import static rescue.util.AppTheme.*;
/** Daily series with shared axes, hit testing and two rendering styles. */
public final class ActivityChart extends JComponent {
    public enum Style { BARS, LINE }
    private final java.util.List<Map.Entry<LocalDate, Integer>> points;
    private final Style style;
    private final String unit;
    private int hovered = -1;
    private static final int LEFT = 38, RIGHT = 12;
    public ActivityChart(Map<LocalDate, Integer> series, Style style, String unit) {
        points = new ArrayList<>(series.entrySet());
        this.style = style;
        this.unit = unit;
        setPreferredSize(new Dimension(230, 156));
        setMinimumSize(new Dimension(120, 110));
        setToolTipText("");
        setName(unit+" by date");
        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                hovered = indexAt(e);
                repaint();
            }
            public void mouseExited(MouseEvent e) {
                hovered = -1;
                repaint();
            }
        };
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
    }
    private int indexAt(MouseEvent e) {
        if (e.getY()<8 || e.getY()>getHeight()-24 || e.getX()<LEFT || e.getX()>=getWidth()-RIGHT) return -1;
        return (int)((long)(e.getX()-LEFT)*points.size()/Math.max(1, getWidth()-LEFT-RIGHT));
    }
    @Override public String getToolTipText(MouseEvent e) {
        int i = indexAt(e);
        if (i<0 || i>=points.size()) return null;
        var p = points.get(i);
        return date(p.getKey(), "EEE, d MMM")+" · "+p.getValue()+" "+unit;
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = smooth(graphics);
        int bottom = getHeight()-29, top = 15, height = Math.max(1, bottom-top), w = Math.max(1, getWidth()-LEFT-RIGHT);
        int peak = points.stream().mapToInt(Map.Entry::getValue).max().orElse(0);
        int step = Math.max(1, (int)Math.ceil(peak/3.0));
        if (step>10)step = ((step+4)/5)*5;
        g.setFont(FontManager.font(FontManager.Face.BODY, 11));
        for (int j = 0;j<=3;j++) {
            int y = bottom-height*j/3;
            g.setColor(BORDER);
            g.drawLine(LEFT, y, LEFT+w, y);
            String tick = String.valueOf(j*step);
            g.setColor(MUTED);
            g.drawString(tick, LEFT-8-g.getFontMetrics().stringWidth(tick), y+4);
        }
        double slot = w/(double)Math.max(1, points.size());
        int stride = Math.max(1, (int)Math.ceil(42/slot));
        Path2D line = new Path2D.Double();
        for (int i = 0;i<points.size();i++) {
            var point = points.get(i);
            int x = LEFT+(int)((i+.5)*slot);
            int y = bottom-(int)Math.round(height*(double)point.getValue()/(3*step));
            if (style==Style.BARS) {
                int bw = Math.max(2, (int)Math.min(44, slot*.63));
                g.setColor(i==hovered || point.getValue()==peak ? BLUE : c(0xA8C7F8));
                g.fillRoundRect(x-bw/2, y, bw, bottom-y, 6, 6);
            } else{
                if (i==0)line.moveTo(x, y);
                else line.lineTo(x, y);
                g.setColor(BLUE);
                int r = i==hovered?5:3;
                g.fillOval(x-r, y-r, 2*r, 2*r);
            }
            if (i%stride==0) {
                String day = date(point.getKey(), points.size()>7?"d":"EEE");
                g.setColor(MUTED);
                g.drawString(day, x-g.getFontMetrics().stringWidth(day)/2, bottom+18);
            }
        }
        if (style==Style.LINE) {
            g.setColor(BLUE);
            g.setStroke(new BasicStroke(2.3f));
            g.draw(line);
        }
        if (peak==0) {
            String msg = "No "+unit+" recorded";
            int sw = g.getFontMetrics().stringWidth(msg), x = LEFT+(w-sw)/2, y = top+height/2;
            g.setColor(WHITE);
            g.fillRoundRect(x-6, y-15, sw+12, 21, 8, 8);
            g.setColor(MUTED);
            g.drawString(msg, x, y);
        }
        g.dispose();
    }
}
