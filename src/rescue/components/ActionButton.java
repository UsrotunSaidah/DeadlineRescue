package rescue.components;
import java.awt.*;
import javax.swing.*;
import rescue.util.FontManager;
import static rescue.util.AppTheme.*;
public final class ActionButton extends JButton {
    private final Color surface;
    public ActionButton(String title, String icon, Color surface, Color ink, Runnable action) {
        super(title, icon==null?null:new Glyph(icon, ink, 16));
        this.surface = surface;
        setForeground(ink);
        setFont(FontManager.font(FontManager.Face.LABEL, 13));
        setBorder(pad(9, 12));
        setIconTextGap(8);
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addActionListener(e->action.run());
    }
    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = smooth(graphics);
        g.setColor(surface);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        if (getModel().isRollover() || getModel().isPressed()) {
            g.setColor(new Color(100, 140, 205, 48));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        }
        if (hasFocus()) {
            g.setColor(SKY);
            g.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 10, 10);
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
