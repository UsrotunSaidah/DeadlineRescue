package rescue.view;
import java.awt.*;
import java.time.*;
import javax.swing.*;
import rescue.model.WorkspaceData;
import rescue.service.StatisticsService;
import rescue.service.StatisticsService.*;
import rescue.service.StatisticsService.Period;
import rescue.components.*;
import static rescue.util.AppTheme.*;
import static rescue.util.FontManager.Face.*;
public final class StatisticsPanel extends WorkspacePage {
    private WorkspaceData data;
    private final Clock clock;
    private final StatisticsService service;
    private Period selected = Period.WEEK;
    public StatisticsPanel(WorkspaceData data, Clock clock, StatisticsService service) {
        this.data = data;
        this.clock = clock;
        this.service = service;
        render();
    }
    public void setData(WorkspaceData next) {
        data = next;
        render();
    }
    public Period getPeriod() {
        return selected;
    }
    public void selectPeriod(Period period) {
        selected = java.util.Objects.requireNonNull(period);
        render();
    }
    @Override protected void render() {
        if (data==null)return;
        begin();
        Report r = service.summarize(data, selected, LocalDateTime.now(clock));
        JPanel controls = new RoundedPanel(WHITE, new GridLayout(1, 3, 3, 0));
        controls.setBorder(pad(4, 4));
        for (Period period:Period.values()) {
            ActionButton b = new ActionButton(period.toString(), null, period==selected?BLUE:WHITE,
                period==selected?WHITE:MUTED, ()->selectPeriod(period));
            b.getAccessibleContext().setAccessibleDescription(period==selected?"Selected period":"Show "+period);
            controls.add(b);
        }
        section(header("Performance overview", date(r.start(), "d MMM")+" – "+date(r.end(), "d MMM yyyy")+"   /   Academic activity", controls));
        JPanel kpis = grid(compact?2:3, 8);
        kpis.add(new StatCard("Total focus time", duration(r.focus()), "clock", BLUE));
        kpis.add(new StatCard("Task completion", r.completionRate()+"%", "check", BLUE));
        kpis.add(new StatCard("On-time completion", r.onTimeRate()+"%", "calendar", BLUE));
        kpis.add(new StatCard("Daily focus average", duration(r.dailyAverage()), "clock", MUTED));
        kpis.add(new StatCard("Completed tasks", ""+r.done(), "tasks", MUTED));
        kpis.add(new StatCard("Most productive day", r.peak().map(d->date(d, "EEE, d")).orElse("—"), "bolt", MUTED));
        section(kpis);
        section(pair(card("Focus activity", "Focus minutes per day", new ActivityChart(r.dailyFocus(), ActivityChart.Style.BARS, "focus minutes")),
            card("Productivity trend", "Tasks completed per day", new ActivityChart(r.dailyDone(), ActivityChart.Style.LINE, "completed tasks")), .6));
        JPanel breakdown = panel(new BorderLayout(8, 0));
        breakdown.add(new ProgressRing(r.completionRate(), "Complete", false), BorderLayout.WEST);
        JPanel legend = panel(new GridLayout(2, 1, 0, 4));
        legend.add(label(r.done()+"  Completed", LABEL, 14, BLUE));
        legend.add(muted((r.total()-r.done())+"  Active"));
        JPanel wrap = panel(new GridBagLayout());
        wrap.add(legend);
        breakdown.add(wrap);
        JPanel categories = stack();
        r.categories().forEach((name, count)->{
            JPanel row = panel(new BorderLayout(8, 4));
            row.add(label(name, LABEL, 13, TEXT));
            row.add(muted(count+" tasks"), BorderLayout.EAST);
            row.add(new Meter(count, r.total(), SKY, name+" · "+StatisticsService.percent(count, r.total())+"%"), BorderLayout.SOUTH);
            line(categories, row);
        });
        if (r.total()==0)line(categories, muted("No tasks in this period."));
        section(pair(card("Task completion", r.total()+" tasks in this period", breakdown),
            card("Category distribution", "Share of tasks by category", categories), .5));
        JPanel allocation = stack();
        int max = r.allocation().values().stream().mapToInt(a->Math.max(a.estimated(), a.tracked())).max().orElse(0);
        r.allocation().forEach((name, a)->{
            JPanel row = panel(new BorderLayout(8, 4));
            row.add(label(name, LABEL, 13, TEXT));
            row.add(muted(duration(a.estimated())+"  /  "+duration(a.tracked())), BorderLayout.EAST);
            JPanel bars = grid(1, 3);
            bars.add(new Meter(a.estimated(), max, c(0xAAB8CA), name+" · Estimated "+duration(a.estimated())));
            bars.add(new Meter(a.tracked(), max, BLUE, name+" · Tracked "+duration(a.tracked())));
            row.add(bars, BorderLayout.SOUTH);
            line(allocation, row);
        });
        if (r.allocation().isEmpty())line(allocation, muted("No estimates or tracked time."));
        section(pair(card("Estimated vs tracked time", "Slate · total estimate      Blue · tracked this period", allocation), insight(r), .58));
        finish();
    }
    private JPanel insight(Report r) {
        JPanel p = stack();
        String headline = r.peak().map(d->date(d, "EEEE, d MMM")).orElse("No focus recorded");
        line(p, label(headline, SECTION, 20, TEXT));
        String message = r.peak().map(d->duration(r.dailyFocus().get(d))+" of focus on your most productive day. ")
            .orElse("Log a focus session to see your most productive day. ");
        if (r.previousFocus()>0) {
            int delta = StatisticsService.percent(r.focus()-r.previousFocus(), r.previousFocus());
            message+="Focus time is "+(delta==0?"unchanged":Math.abs(delta)+"% "+(delta>0?"higher":"lower"))+" compared with the previous period to date.";
        } else message+="There is no previous focus baseline for this comparison.";
        JTextArea note = new JTextArea(message);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setOpaque(false);
        note.setEditable(false);
        note.setFont(rescue.util.FontManager.font(BODY, 14));
        note.setForeground(MUTED);
        note.setColumns(18);
        line(p, note);
        return card("Productivity insight", "Based on logged focus", p);
    }
}
