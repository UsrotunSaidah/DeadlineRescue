package rescue.view;
import java.awt.*;
import javax.swing.*;
import java.time.*;
import java.util.Comparator;
import java.util.List;
import rescue.model.WorkspaceData;
import rescue.model.WorkspaceData.Task;
import rescue.service.StatisticsService;
import rescue.service.StatisticsService.Period;
import rescue.components.*;
import static rescue.view.Navigation.Page.*;
import static rescue.util.AppTheme.*;
import static rescue.util.FontManager.Face.*;
public final class DashboardPanel extends WorkspacePage {
    private final Navigation nav;
    private final Clock clock;
    private final StatisticsService service;
    private WorkspaceData data;
    public DashboardPanel(WorkspaceData data, Clock clock, StatisticsService service, Navigation nav) {
        this.data = data;
        this.clock = clock;
        this.service = service;
        this.nav = nav;
        render();
    }
    public void setData(WorkspaceData next) {
        data = next;
        render();
    }
    @Override protected void render() {
        if (data==null)return;
        begin();
        LocalDateTime now = LocalDateTime.now(clock);
        List<Task> active = service.active(data, now);
        int done = (int)data.tasks().stream().filter(t->t.doneAt(now)).count(), total = done+active.size();
        long urgent = active.stream().filter(t->service.urgent(t, now)).count();
        long overdue = active.stream().filter(t->t.due().isBefore(now)).count();
        section(label(date(now.toLocalDate(), "EEEE, d MMMM yyyy").toUpperCase(java.util.Locale.ENGLISH), LABEL, 12, MUTED));
        section(header("Your workspace", "Hello, "+data.user()+". You have "+active.size()+" active tasks and "+urgent+" due within 48 hours.",
            button("New task", "add", ADD_TASK, true)));
        JPanel kpis = grid(compact?3:5, 8);
        kpis.add(new StatCard("Total tasks", ""+total, "tasks", BLUE));
        kpis.add(new StatCard("Active tasks", ""+active.size(), "play", BLUE));
        kpis.add(new StatCard("Completed", ""+done, "check", GREEN));
        kpis.add(new StatCard("Urgent", ""+urgent, "bolt", AMBER));
        kpis.add(new StatCard("Overdue", ""+overdue, "alert", RED));
        section(kpis);
        if (active.isEmpty())section(card("Today’s focus", "Your queue is clear.", button("New task", "add", ADD_TASK, true)));
        else section(new HeroCard(active.get(0), now, nav));
        section(pair(queue(active), deadlines(active, now), .57));
        var week = service.summarize(data, Period.WEEK, now);
        JPanel productivity = panel(new BorderLayout(0, 12));
        JPanel figures = grid(3, 8);
        figures.add(figure("Completion", StatisticsService.percent(done, total)+"%"));
        figures.add(figure("Focus today", duration(week.dailyFocus().get(now.toLocalDate()))));
        figures.add(figure("Done this week", ""+week.done()));
        productivity.add(figures, BorderLayout.NORTH);
        productivity.add(new ActivityChart(week.dailyFocus(), ActivityChart.Style.BARS, "focus minutes"));
        JPanel quick = grid(1, 4);
        quick.add(button("Add task", "add", ADD_TASK, false));
        quick.add(button("Focus mode", "play", FOCUS, false));
        quick.add(button("Priority center", "tasks", PRIORITY, false));
        quick.add(button("Calendar", "calendar", CALENDAR, false));
        quick.add(button("Statistics", "chart", STATISTICS, false));
        section(pair(card("Productivity overview", "Daily focus this week", productivity), card("Quick actions", "", quick), .68));
        finish();
    }
    private ActionButton button(String title, String icon, Navigation.Page page, boolean primary) {
        return new ActionButton(title, icon, primary?BLUE:TINT, primary?WHITE:BLUE, ()->nav.open(page, null));
    }
    private JPanel figure(String caption, String value) {
        JPanel p = panel(new BorderLayout());
        p.add(muted(caption), BorderLayout.NORTH);
        p.add(label(value, NUMBER, 22, TEXT));
        return p;
    }
    private JPanel queue(List<Task> active) {
        JPanel rows = stack();
        for (Task t:active.stream().limit(3).toList()) {
            line(rows, new TaskCard(t, () -> nav.open(DETAILS, t.id())));
        }
        if (active.isEmpty())line(rows, muted("No active tasks to rank."));
        return card("Priority queue", "Highest scores first", rows);
    }
    private JPanel deadlines(List<Task> active, LocalDateTime now) {
        JPanel rows = stack();
        List<Task> upcoming = active.stream().filter(t->!t.due().isBefore(now)).sorted(Comparator.comparing(Task::due)).limit(3).toList();
        for (Task t:upcoming) {
            if (rows.getComponentCount() > 0) {
                JPanel connector = row(0);
                connector.add(Box.createHorizontalStrut(19));
                JPanel stroke = new JPanel();
                stroke.setBackground(BORDER);
                stroke.setPreferredSize(new Dimension(2, 8));
                connector.add(stroke);
                connector.setAlignmentX(Component.LEFT_ALIGNMENT);
                rows.add(connector);
            }
            JPanel r = panel(new BorderLayout(12, 0));
            RoundedPanel badge = new RoundedPanel(TINT, new GridLayout(2, 1));
            badge.setBorder(pad(3, 8));
            JLabel day = label(date(t.due().toLocalDate(), "dd"), NUMBER, 17, BLUE);
            day.setHorizontalAlignment(0);
            JLabel month = label(date(t.due().toLocalDate(), "MMM"), LABEL, 11, MUTED);
            month.setHorizontalAlignment(0);
            badge.add(day);
            badge.add(month);
            r.add(badge, BorderLayout.WEST);
            JPanel text = panel(new GridLayout(2, 1));
            text.add(label(t.title(), LABEL, 14, TEXT));
            text.add(label(countdown(now, t.due()), BODY, 12, service.urgent(t, now)?AMBER:MUTED));
            r.add(text);
            r.setAlignmentX(Component.LEFT_ALIGNMENT);
            rows.add(r);
        }
        if (upcoming.isEmpty())line(rows, muted("No upcoming deadlines."));
        return card("Upcoming deadlines", "Next scheduled submissions", rows);
    }
}
