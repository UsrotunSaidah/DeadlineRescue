package rescue.demo;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import rescue.model.*;
import rescue.model.WorkspaceData.Task;
import rescue.components.*;
import rescue.service.StatisticsService;
import rescue.view.*;
import rescue.view.Navigation.Page;
import static rescue.util.AppTheme.*;
import static rescue.util.FontManager.Face.*;
/** Example host. Production apps can mount either panel directly in their CardLayout. */
public final class DemoRunner {
    private final Clock clock = Clock.systemDefaultZone();
    private final WorkspaceSource source = new DemoSource(Clock.fixed(clock.instant(), clock.getZone()));
    private final StatisticsService service = new StatisticsService();
    private final JFrame frame = new JFrame("Deadline Rescue · Academic workspace");
    private final JPanel center = panel(new CardLayout()), rail = new JPanel(new BorderLayout(0, 24));
    private final JLabel status = muted("Loading workspace…"), crumb = label("", LABEL, 13, MUTED);
    private final JLabel profile = label("", LABEL, 14, WHITE);
    private Page page = Page.DASHBOARD;
    private DashboardPanel dashboard;
    private StatisticsPanel statistics;
    private WorkspaceData data;
    private boolean loading;
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->new DemoRunner().start());
    }
    private void start() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(BG);
        frame.setContentPane(shell);
        rail.setBackground(NAVY);
        rail.setBorder(pad(24, 16));
        rail.setPreferredSize(new Dimension(216, 1));
        JPanel left = panel(new BorderLayout(0, 32));
        JLabel brand = label("Deadline Rescue", SECTION, 17, WHITE);
        brand.setIcon(new Glyph("bolt", SKY, 27));
        brand.setIconTextGap(8);
        left.add(brand, BorderLayout.NORTH);
        rail.add(left, BorderLayout.NORTH);
        profile.setIcon(new Glyph("grid", SKY, 18));
        profile.setIconTextGap(10);
        rail.add(profile, BorderLayout.SOUTH);
        shell.add(rail, BorderLayout.WEST);
        JPanel main = panel(new BorderLayout());
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(WHITE);
        bar.setBorder(pad(11, 28));
        bar.add(crumb);
        JPanel right = row(12);
        right.add(new ActionButton("Refresh", null, TINT, BLUE, this::refresh));
        bar.add(right, BorderLayout.EAST);
        main.add(bar, BorderLayout.NORTH);
        main.add(center);
        center.add(status, "loading");
        shell.add(main);
        frame.setMinimumSize(new Dimension(880, 640));
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(1440, bounds.width), Math.min(900, bounds.height));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.addWindowFocusListener(new WindowAdapter() {
            public void windowGainedFocus(WindowEvent e) {
                if (data!=null)refresh();
            }});
        Timer tick = new Timer(60000, e->{if (data!=null) {
                dashboard.setData(data);statistics.setData(data);
            }});
        tick.start();
        refresh();
    }
    private void refresh() {
        if (loading)return;
        loading = true;
        new SwingWorker<WorkspaceData, Void>() {
            protected WorkspaceData doInBackground() throws Exception{return source.load();
            }
            protected void done() {
                loading = false;
                try{
                    data = get();
                    profile.setText(data.user());
                    if (dashboard==null) {
                        dashboard = new DashboardPanel(data, clock, service, DemoRunner.this::navigate);
                        statistics = new StatisticsPanel(data, clock, service);
                        center.add(dashboard, Page.DASHBOARD.name());
                        center.add(statistics, Page.STATISTICS.name());
                    } else {
                        dashboard.setData(data);
                        statistics.setData(data);
                    }
                    showPage(page);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Loading interrupted. Use Refresh.");
                }
                catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(frame, e.getCause().getMessage(), "Could not refresh workspace", JOptionPane.ERROR_MESSAGE);
                    status.setText("Data unavailable. Use Refresh to retry.");
                }
            }
        }.execute();
    }
    private JPanel navigation() {
        JPanel nav = stack();
        line(nav, label("WORKSPACE", LABEL, 11, c(0x94A3B8)));
        nav.add(Box.createVerticalStrut(4));
        for (Page dest:new Page[]{Page.DASHBOARD, Page.STATISTICS}) {
            boolean selected = page==dest;
            ActionButton b = new ActionButton(dest==Page.DASHBOARD?"Dashboard":"Statistics", dest==Page.DASHBOARD?"grid":"chart",
                selected?c(0x203657):NAVY, selected?WHITE:c(0xADBBD0), ()->showPage(dest));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            line(nav, b);
        }
        return nav;
    }
    private void showPage(Page dest) {
        page = dest;
        ((CardLayout)center.getLayout()).show(center, dest.name());
        JPanel top = (JPanel)((BorderLayout)rail.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        Component old = ((BorderLayout)top.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (old!=null)top.remove(old);
        top.add(navigation());
        rail.revalidate();
        rail.repaint();
        crumb.setText("Workspace   /   "+(dest==Page.DASHBOARD?"Dashboard":"Statistics"));
    }
    private void navigate(Page dest, String id) {
        if (dest==Page.DASHBOARD || dest==Page.STATISTICS) {
            showPage(dest);
            return;
        }
        Task task = data.tasks().stream().filter(t->t.id().equals(id)).findFirst().orElse(null);
        if (dest==Page.DETAILS && task!=null) {
            String details = task.title()+"\n"+task.category()+"\n\nDeadline   "+task.due().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                +"\nPriority   "+task.score()+" / 100\nProgress   "+task.progress()+"%\nEstimate   "+duration(task.estimateMinutes());
            JOptionPane.showMessageDialog(frame, details, "Task details", JOptionPane.PLAIN_MESSAGE);
            return;
        }
        String module = switch (dest) {
            case ADD_TASK->"Task Management";
            case FOCUS->"Pomodoro";
            case PRIORITY->"Priority Center";
            case CALENDAR->"Calendar";
            default->dest.name();
        };
        JOptionPane.showMessageDialog(frame, "Navigation request → "+module+(task==null?"":"\nTask: "+task.title()+" ("+id+")")
            +"\n\nIn the group project, the host opens this module.", "Demo handoff", JOptionPane.INFORMATION_MESSAGE);
    }
}
