package rescue.components;
import java.awt.*;
import javax.swing.*;
import java.time.*;
import rescue.model.WorkspaceData.Task;
import rescue.view.Navigation;
import static rescue.view.Navigation.Page.*;
import static rescue.util.AppTheme.*;
import static rescue.util.FontManager.Face.*;
public final class HeroCard extends JPanel {
    public HeroCard(Task task, LocalDateTime now, Navigation nav) {
        super(new BorderLayout(16, 0));
        setOpaque(false);
        setBorder(pad(20, 24));
        JPanel copy = panel(new BorderLayout(0, 6));
        copy.add(label("TODAY’S FOCUS", LABEL, 12, c(0xA7CBFF)), BorderLayout.NORTH);
        JLabel title = label(task.title(), TITLE, 28, WHITE);
        title.setToolTipText(task.title());
        copy.add(title);
        copy.add(label(task.category()+"    /    Priority "+task.score()+" of 100    /    "+countdown(now, task.due()), BODY, 13, c(0xCCD9EC)), BorderLayout.SOUTH);
        JPanel left = panel(new BorderLayout(0, 12));
        left.add(copy);
        JPanel actions = row(0);
        actions.add(new ActionButton("Start focus", "play", BLUE, WHITE, ()->nav.open(FOCUS, task.id())));
        actions.add(Box.createHorizontalStrut(8));
        actions.add(new ActionButton("View details", null, c(0x2A405E), WHITE, ()->nav.open(DETAILS, task.id())));
        left.add(actions, BorderLayout.SOUTH);
        add(left);
        add(new ProgressRing(task.progress(), "Task progress", true), BorderLayout.EAST);
    }
    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = smooth(graphics);
        int w = getWidth(), h = getHeight();
        g.setPaint(new GradientPaint(0, 0, NAVY, w, h, c(0x193D68)));
        g.fillRoundRect(0, 0, w, h, 16, 16);
        g.clip(new java.awt.geom.RoundRectangle2D.Double(0, 0, w, h, 16, 16));
        g.setColor(new Color(160, 195, 240, 25));
        for (int r = 88;r<350;r+=22)g.drawOval(w-108-r, h/2-r, 2*r, 2*r);
        g.dispose();
        super.paintComponent(graphics);
    }
}
