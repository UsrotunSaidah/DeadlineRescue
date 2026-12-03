package rescue.view;
@FunctionalInterface
public interface Navigation {
    enum Page { DASHBOARD, STATISTICS, ADD_TASK, FOCUS, PRIORITY, CALENDAR, DETAILS }
    void open(Page page, String taskId);
}
