package rescue.service;
import rescue.model.WorkspaceData;
import rescue.model.WorkspaceData.*;
import java.time.*;
import java.time.temporal.*;
import java.util.*;
public final class StatisticsService {
    public enum Period {
        TODAY("Today"), WEEK("This Week"), MONTH("This Month");
        private final String label;
        Period(String label) { this.label = label;
        }
        public String toString() { return label;
        }
        LocalDate start(LocalDate day) {
            return switch (this) {
                case TODAY -> day;
                case WEEK -> day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                case MONTH -> day.withDayOfMonth(1);
            };
        }
    }
    public record Allocation(int estimated, int tracked) {}
    public record Report(LocalDate start, LocalDate end, Map<LocalDate, Integer> dailyFocus,
        Map<LocalDate, Integer> dailyDone, Map<String, Integer> categories,
        Map<String, Allocation> allocation, int total, int done, int onTime,
        int focus, int previousFocus) {
        public int completionRate() { return percent(done, total);
        }
        public int onTimeRate() { return percent(onTime, done);
        }
        public int dailyAverage() { return Math.round((float) focus / dailyFocus.size());
        }
        public Optional<LocalDate> peak() {
            return dailyFocus.entrySet().stream().filter(e -> e.getValue() > 0)
                .max(Map.Entry.comparingByValue()).map(Map.Entry::getKey);
        }
    }
    public static int percent(int value, int total) {
        return total == 0 ? 0 : (int) Math.round(value * 100.0 / total);
    }
    public List<Task> active(WorkspaceData data, LocalDateTime now) {
        return data.tasks().stream().filter(t -> !t.created().isAfter(now) && !t.doneAt(now))
            .sorted(Comparator.comparingInt(Task::score).reversed().thenComparing(Task::due)
            .thenComparing(Task::id)).toList();
    }
    public boolean urgent(Task t, LocalDateTime now) {
        return !t.due().isBefore(now) && !t.due().isAfter(now.plusHours(48));
    }
    public Report summarize(WorkspaceData data, Period period, LocalDateTime now) {
        LocalDate end = now.toLocalDate(), start = period.start(end);
        LocalDate previousStart = switch (period) {
            case TODAY -> start.minusDays(1);
            case WEEK -> start.minusWeeks(1);
            case MONTH -> start.minusMonths(1);
        };
        LocalDate previousEnd = previousStart.plusDays(ChronoUnit.DAYS.between(start, end));
        if (!previousEnd.isBefore(start)) previousEnd = start.minusDays(1);
        Map<LocalDate, Integer> focus = new LinkedHashMap<>(), completions = new LinkedHashMap<>();
        start.datesUntil(end.plusDays(1)).forEach(day -> { focus.put(day, 0); completions.put(day, 0);
        });
        Map<String, Integer> categories = new TreeMap<>(), estimates = new TreeMap<>(), tracked = new TreeMap<>();
        Map<String, String> cohort = new HashMap<>();
        int done = 0, onTime = 0, prior = 0;
        for (Task t : data.tasks()) {
            if (t.created().isAfter(now) || (t.completed() != null && t.completed().isBefore(start.atStartOfDay()))) continue;
            cohort.put(t.id(), t.category());
            categories.merge(t.category(), 1, Integer::sum);
            estimates.merge(t.category(), t.estimateMinutes(), Integer::sum);
            if (t.doneAt(now)) {
                done++;
                completions.merge(t.completed().toLocalDate(), 1, Integer::sum);
                if (!t.completed().isAfter(t.due())) onTime++;
            }
        }
        for (Entry e : data.entries()) {
            if (e.kind() == Kind.FOCUS) {
                focus.computeIfPresent(e.date(), (day, minutes) -> minutes + e.minutes());
                if (!e.date().isBefore(previousStart) && !e.date().isAfter(previousEnd)) prior += e.minutes();
            } else if (focus.containsKey(e.date()) && cohort.containsKey(e.taskId()))
            tracked.merge(cohort.get(e.taskId()), e.minutes(), Integer::sum);
        }
        Map<String, Allocation> allocation = new LinkedHashMap<>();
        estimates.forEach((key, value) -> allocation.put(key, new Allocation(value, tracked.getOrDefault(key, 0))));
        int minutes = focus.values().stream().mapToInt(Integer::intValue).sum();
        return new Report(start, end, focus, completions, categories, allocation, cohort.size(), done, onTime, minutes, prior);
    }
}
