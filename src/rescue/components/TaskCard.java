package rescue.components;
import rescue.model.WorkspaceData.Task;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import static rescue.util.AppTheme.*;
import static rescue.util.FontManager.Face.*;
/** Queue item. One Swing button provides mouse and keyboard activation. */
public final class TaskCard extends JButton {
    public TaskCard(Task task, Runnable showDetails) {
        setLayout(new BorderLayout(8, 4));
        setContentAreaFilled(false);
        setOpaque(false);
        setBorder(pad(4, 6));
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("View details · " + task.title());
        getAccessibleContext().setAccessibleName("View details for " + task.title());
        setRolloverEnabled(true);
        addActionListener(e -> showDetails.run());
        add(label(task.title(), LABEL, 14, TEXT));
        add(label(Integer.toString(task.score()), NUMBER, 17, BLUE), BorderLayout.EAST);
        JPanel info = panel(new BorderLayout(0, 5));
        info.add(muted(date(task.due().toLocalDate(), "d MMM") + "   ·   " +
            task.progress() + "% complete"), BorderLayout.NORTH);
        info.add(new Meter(task.progress(), 100, SKY, null));
        add(info, BorderLayout.SOUTH);
    }
    @Override protected void paintComponent(Graphics graphics) {
        if (hasFocus() || getModel().isRollover()) {
            Graphics2D g = smooth(graphics);
            g.setColor(TINT);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g.dispose();
        }
        super.paintComponent(graphics);
    }
}
