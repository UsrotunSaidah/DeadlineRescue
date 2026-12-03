package rescue.components;
import java.awt.*;
import javax.swing.*;
import static rescue.util.AppTheme.*;
import static rescue.util.FontManager.Face.*;
public final class StatCard extends RoundedPanel {
    public StatCard(String title, String value, String icon, Color accent) {
        super(WHITE, new BorderLayout(0, 8));
        JLabel caption = label(title, LABEL, 13, MUTED);
        caption.setIcon(new Glyph(icon, accent, 16));
        caption.setIconTextGap(8);
        add(caption, BorderLayout.NORTH);
        JLabel number = label(value, NUMBER, 34, TEXT);
        number.setToolTipText(value);
        add(number);
    }
}
