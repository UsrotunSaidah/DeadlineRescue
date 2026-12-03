package rescue.components;
import javax.swing.*;
import java.awt.*;
import static rescue.util.AppTheme.*;
public class RoundedPanel extends JPanel {
    private final Color surface;
    public RoundedPanel(Color surface, LayoutManager layout) {
        super(layout);
        this.surface = surface;
        setOpaque(false);
        setBorder(pad(16, 18));
    }
    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = smooth(graphics);
        int w = getWidth()-2, h = getHeight()-3;
        g.setColor(new Color(15, 23, 42, 9));
        g.fillRoundRect(1, 2, w, h, 16, 16);
        g.setColor(surface);
        g.fillRoundRect(0, 0, w, h, 16, 16);
        g.setColor(surface.equals(WHITE)?BORDER:surface);
        g.drawRoundRect(0, 0, w, h, 16, 16);
        g.dispose();
        super.paintComponent(graphics);
    }
}
