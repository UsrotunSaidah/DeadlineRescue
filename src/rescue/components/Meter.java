package rescue.components;
import java.awt.*;
import javax.swing.*;
import static rescue.util.AppTheme.*;
public final class Meter extends JComponent {
    private final int value, max;
    private final Color color;
    public Meter(int value, int max, Color color, String tip) {
        this.value = value;
        this.max = max;
        this.color = color;
        setPreferredSize(new Dimension(80, 6));
        setToolTipText(tip);
    }
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = smooth(graphics);
        g.setColor(BORDER);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
        g.setColor(color);
        g.fillRoundRect(0, 0, (int)Math.round(getWidth()*(double)value/Math.max(1, max)), getHeight(), 6, 6);
        g.dispose();
    }
}
