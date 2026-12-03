package rescue.components;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import javax.swing.*;
import rescue.util.FontManager;
import static rescue.util.AppTheme.*;
public final class ProgressRing extends JComponent {
    private final int value;
    private final String caption;
    private final boolean dark;
    private float shown;
    private Timer animation;
    public ProgressRing(int value, String caption, boolean dark) {
        this.value = value;
        this.caption = caption;
        this.dark = dark;
        shown = value;
        setPreferredSize(new Dimension(166, 140));
        setToolTipText(caption+" · "+value+"%");
    }
    @Override public void addNotify() {
        super.addNotify();
        shown = 0;
        animation = new Timer(18, e->{shown = Math.min(value, shown+5);repaint();if (shown>=value) ((Timer)e.getSource()).stop();
        });
        animation.start();
    }
    @Override public void removeNotify() {
        if (animation!=null)animation.stop();
        shown = value;
        super.removeNotify();
    }
    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = smooth(graphics);
        int d = Math.min(118, Math.min(getWidth(), getHeight())-16);
        int x = (getWidth()-d)/2, y = (getHeight()-d)/2;
        g.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(dark?c(0x365478):BORDER);
        g.drawOval(x, y, d, d);
        g.setColor(dark?SKY:BLUE);
        g.draw(new Arc2D.Double(x, y, d, d, 90, -shown*3.6, Arc2D.OPEN));
        g.setFont(FontManager.font(FontManager.Face.NUMBER, 29));
        g.setColor(dark?WHITE:TEXT);
        centered(g, value+"%", getHeight()/2+3);
        g.setFont(FontManager.font(FontManager.Face.LABEL, 11));
        g.setColor(dark?c(0xC1D4EC):MUTED);
        centered(g, caption, getHeight()/2+21);
        g.dispose();
    }
    private void centered(Graphics2D g, String text, int y) {
        g.drawString(text, (getWidth()-g.getFontMetrics().stringWidth(text))/2, y);
    }
}
