package rescue;

import rescue.model.*;
import rescue.model.WorkspaceData.*;
import rescue.service.StatisticsService;
import rescue.service.StatisticsService.Period;
import rescue.view.*;
import rescue.components.*;
import rescue.demo.DemoSource;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** Runs on a headless machine. Throws AssertionError on any failed check. */
public final class WorkspaceTest {
    private static final LocalDateTime NOW=LocalDateTime.of(2026,12,3,14,0);
    private static final Clock CLOCK=Clock.fixed(NOW.toInstant(ZoneOffset.UTC),ZoneOffset.UTC);
    private static final StatisticsService SERVICE=new StatisticsService();
    private static int checks;
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);checks++;
    }
    private static Task task(String id,LocalDateTime deadline,LocalDateTime done,int score){
        return new Task(id,id,"Course",NOW.minusMonths(2),deadline,done,score,30,100);
    }
    private static Entry log(String id,int days,Kind kind,int minutes){
        return new Entry(id,NOW.toLocalDate().plusDays(days),kind,minutes);
    }
    private static WorkspaceData fixture(){
        return new WorkspaceData("Student",List.of(task("active",NOW.plusHours(2),null,96),
                task("overdue",NOW.minusHours(1),null,88),task("late",NOW.minusDays(1),NOW,60),
                task("on time",NOW.minusDays(2),NOW.minusDays(2),35),
                task("previous",NOW.minusDays(5),NOW.minusDays(5),45)),List.of(
                log("active",0,Kind.FOCUS,30),log("active",-2,Kind.FOCUS,60),log("active",-7,Kind.FOCUS,90),
                log("late",0,Kind.TRACKED,40),log("active",-2,Kind.TRACKED,15)));
    }
    private static void calculations(){
        var d=fixture();var week=SERVICE.summarize(d,Period.WEEK,NOW);
        var today=SERVICE.summarize(d,Period.TODAY,NOW);
        check(week.focus()==90 && week.previousFocus()==90,"matched previous week");
        check(week.total()==4 && week.done()==2 && week.onTime()==1,"overlap and deadlines");
        check(week.completionRate()==50 && week.onTimeRate()==50,"rates");
        check(week.dailyAverage()==23 && week.dailyFocus().size()==4,"elapsed days include zeros");
        check(week.peak().orElseThrow().equals(NOW.minusDays(2).toLocalDate()),"peak");
        check(today.total()==3 && today.done()==1 && today.focus()==30,"today cohort");
        check(today.allocation().get("Course").tracked()==40 && week.allocation().get("Course").tracked()==55,"tracking independent of focus");
        check(week.allocation().get("Course").estimated()==400 && week.categories().get("Course")==4,"estimate and category");
        var month=SERVICE.summarize(d,Period.MONTH,NOW);
        check(month.dailyFocus().size()==3 && month.done()==2,"month boundary");
        var active=SERVICE.active(d,NOW);
        check(active.size()==2 && active.get(0).id().equals("active"),"priority order");
        check(SERVICE.urgent(active.get(0),NOW) && !SERVICE.urgent(active.get(1),NOW),"urgent excludes overdue");
        var empty=SERVICE.summarize(new WorkspaceData("User",List.of(),List.of()),Period.MONTH,NOW);
        check(empty.peak().isEmpty() && empty.onTimeRate()==0 && empty.completionRate()==0,"empty denominators");
        try{new WorkspaceData("X",List.of(),List.of(log("missing",0,Kind.FOCUS,25)));throw new AssertionError("missing reference");}
        catch(IllegalArgumentException expected){checks++;}
    }
    private static List<Component> descendants(Container root){
        List<Component> list=new ArrayList<>();
        for(Component c:root.getComponents()){list.add(c);if(c instanceof Container p)list.addAll(descendants(p));}
        return list;
    }
    private static void click(Container root,String title){
        descendants(root).stream().filter(c->c instanceof JButton b && title.equals(b.getText()))
                .map(c->(JButton)c).findFirst().orElseThrow().doClick(0);
    }
    private static boolean hasText(Container p,String text){
        return descendants(p).stream().anyMatch(c->c instanceof JLabel l && text.equals(l.getText()));
    }
    private static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container p)layout(p);}
    private static void render(JComponent panel,int width,String path) throws Exception {
        panel.setSize(width,810);layout(panel);
        JViewport viewport=(JViewport)descendants(panel).stream().filter(c->c instanceof JViewport).findFirst().orElseThrow();
        viewport.dispatchEvent(new java.awt.event.ComponentEvent(viewport,java.awt.event.ComponentEvent.COMPONENT_RESIZED));
        layout(panel);layout(panel);
        BufferedImage img=new BufferedImage(width,810,BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();
        panel.printAll(g);g.dispose();if(path!=null)ImageIO.write(img,"png",new File(path));
        check(descendants(panel).stream().anyMatch(c->c instanceof StatCard && c.getWidth()>100),"KPI cards have usable width");
    }
    private static void ui(String dir) throws Exception {
        var demo=new DemoSource(CLOCK).load();List<String> routes=new ArrayList<>();
        var dash=new DashboardPanel(demo,CLOCK,SERVICE,(page,id)->routes.add(page+"/"+id));
        render(dash,1190,dir==null?null:dir+"/dashboard.png");
        for(String title:List.of("New task","Start focus","View details","Add task","Focus mode","Priority center","Calendar","Statistics"))click(dash,title);
        check(routes.equals(List.of("ADD_TASK/null","FOCUS/a0","DETAILS/a0","ADD_TASK/null","FOCUS/null","PRIORITY/null","CALENDAR/null","STATISTICS/null")),"action routes and IDs");
        TaskCard queueCard=(TaskCard)descendants(dash).stream().filter(c->c instanceof TaskCard).findFirst().orElseThrow();
        queueCard.doClick(0);
        check(routes.get(routes.size()-1).equals("DETAILS/a0"),"queue details");
        var stats=new StatisticsPanel(demo,CLOCK,SERVICE);
        render(stats,1190,dir==null?null:dir+"/statistics.png");
        var chart=(ActivityChart)descendants(stats).stream().filter(c->c instanceof ActivityChart).findFirst().orElseThrow();
        check(chart.getToolTipText(new MouseEvent(chart,MouseEvent.MOUSE_MOVED,0,0,50,25,0,false)).contains("focus minutes"),"chart hover");
        stats.setData(fixture());click(stats,"Today");
        check(stats.getPeriod()==Period.TODAY && hasText(stats,"30m"),"today filter recomputes");
        click(stats,"This Month");check(stats.getPeriod()==Period.MONTH && hasText(stats,"1h 30m"),"month filter recomputes");
        click(stats,"This Week");check(stats.getPeriod()==Period.WEEK,"week selector");
        var empty=new WorkspaceData("Empty",List.of(),List.of());stats.setData(empty);dash.setData(empty);
        check(hasText(stats,"No focus recorded") && hasText(dash,"No active tasks to rank."),"empty refresh");
        render(stats,650,null);render(dash,650,null);
        var tiles=descendants(stats).stream().filter(c->c instanceof StatCard).toList();
        check(tiles.get(0).getY()==tiles.get(1).getY() && tiles.get(2).getY()>tiles.get(0).getY(),"compact two-column layout");
        check(stats.getPeriod()==Period.WEEK,"refresh preserves period");
    }
    public static void main(String[] args) throws Exception{
        calculations();SwingUtilities.invokeAndWait(()->{
            try{ui(args.length==0?null:args[0]);}catch(Exception e){throw new RuntimeException(e);}
        });
        System.out.println("Passed "+checks+" checks.");
    }
}
