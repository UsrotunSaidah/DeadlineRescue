package rescue.components;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import static rescue.util.AppTheme.*;
public final class SlimScrollBar extends BasicScrollBarUI {
    @Override protected JButton createDecreaseButton(int direction) { return spacer();
    }
    @Override protected JButton createIncreaseButton(int direction) { return spacer();
    }
    private JButton spacer() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }
    @Override protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
        g.setColor(BG);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }
    @Override protected void paintThumb(Graphics graphics, JComponent c, Rectangle bounds) {
        Graphics2D g = smooth(graphics);
        g.setColor(isDragging ? MUTED : c(0xC6CFDC));
        g.fillRoundRect(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4, 6, 6);
        g.dispose();
    }
}
