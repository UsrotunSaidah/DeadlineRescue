package rescue.view;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import static rescue.util.AppTheme.*;
import static rescue.util.FontManager.Face.*;
import rescue.components.RoundedPanel;
abstract class WorkspacePage extends JPanel {
    protected final JPanel content = panel(new GridBagLayout());
    protected boolean compact;
    protected final JScrollPane scroll;
    private int index;
    WorkspacePage() {
        super(new BorderLayout());
        setBackground(BG);
        JPanel canvas = new JPanel(new BorderLayout()) {
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = 1;
                return d;
            }
        };
        canvas.setBackground(BG);
        canvas.add(content, BorderLayout.NORTH);
        scroll = new JScrollPane(canvas, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new rescue.components.SlimScrollBar());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                boolean narrow = scroll.getViewport().getWidth()<940;
                if (narrow!=compact) {
                    compact = narrow;
                    render();
                }
            }
        });
    }
    protected abstract void render();
    protected void begin() {
        content.removeAll();
        index = 0;
        content.setBorder(pad(24, compact?16:32));
    }
    protected void section(JComponent item) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = index++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 16, 0);
        content.add(item, c);
    }
    protected void finish() {
        content.revalidate();
        content.repaint();
    }
    protected JPanel header(String title, String subtitle, JComponent action) {
        JPanel p = panel(new BorderLayout(8, 8)), copy = panel(new BorderLayout(0, 4));
        copy.add(label(title, TITLE, 30, TEXT), BorderLayout.NORTH);
        copy.add(muted(subtitle));
        p.add(copy);
        JPanel right = row(0);
        right.add(action);
        p.add(right, compact?BorderLayout.SOUTH:BorderLayout.EAST);
        return p;
    }
    protected JPanel pair(JComponent left, JComponent right, double leftShare) {
        if (compact) {
            JPanel p = panel(new BorderLayout(0, 16));
            p.add(left, BorderLayout.NORTH);
            p.add(right);
            return p;
        }
        JPanel p = panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = leftShare;
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 0, 8);
        left.setMinimumSize(new Dimension(0, 1));
        p.add(left, c);
        c.gridx = 1;
        c.weightx = 1-leftShare;
        c.insets = new Insets(0, 8, 0, 0);
        right.setMinimumSize(new Dimension(0, 1));
        p.add(right, c);
        return p;
    }
    protected RoundedPanel card(String title, String detail, JComponent body) {
        RoundedPanel p = new RoundedPanel(WHITE, new BorderLayout(0, 12));
        JPanel heading = panel(new BorderLayout(0, 4));
        heading.add(label(title, SECTION, 17, TEXT), BorderLayout.NORTH);
        if (!detail.isEmpty())heading.add(muted(detail));
        p.add(heading, BorderLayout.NORTH);
        p.add(body);
        return p;
    }
}
