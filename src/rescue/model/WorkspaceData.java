package rescue.model;
import java.time.*;
import java.util.*;
/** Immutable snapshot. All timestamps use the workspace's local time zone. */
public record WorkspaceData(String user, List<Task> tasks, List<Entry> entries) {
    public WorkspaceData {
        Objects.requireNonNull(user);
        tasks = List.copyOf(tasks);
        entries = List.copyOf(entries);
        Set<String> ids = new HashSet<>();
        for (Task t : tasks)
            if (!ids.add(t.id())) throw new IllegalArgumentException("Duplicate task: " + t.id());
        for (Entry e : entries)
            if (!ids.contains(e.taskId())) throw new IllegalArgumentException("Unknown task: " + e.taskId());
    }
    public record Task(String id, String title, String category, LocalDateTime created,
        LocalDateTime due, LocalDateTime completed, int score, int progress, int estimateMinutes) {
        public Task {
            for (String field : List.of(id, title, category))
                if (field.isBlank()) throw new IllegalArgumentException("Empty task field");
            Objects.requireNonNull(created);
            Objects.requireNonNull(due);
            if (completed != null && completed.isBefore(created)) throw new IllegalArgumentException("Completion before creation");
            if (score < 0 || score > 100 || progress < 0 || progress > 100 || estimateMinutes < 0)
                throw new IllegalArgumentException("Invalid task metrics");
            if (completed != null) progress = 100;
        }
        public boolean doneAt(LocalDateTime time) { return completed != null && !completed.isAfter(time);
        }
    }
    public enum Kind { FOCUS, TRACKED }
    /** Posted minutes for one local date. The adapter splits sessions spanning midnight. */
    public record Entry(String taskId, LocalDate date, Kind kind, int minutes) {
        public Entry {
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(date);
            Objects.requireNonNull(kind);
            if (minutes < 0) throw new IllegalArgumentException("Negative duration");
        }
    }
}
