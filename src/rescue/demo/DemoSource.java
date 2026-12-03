package rescue.demo;
import rescue.model.*;
import rescue.model.WorkspaceData.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.net.URISyntaxException;
import java.util.*;
import java.util.logging.Logger;
public final class DemoSource implements WorkspaceSource {
    private static final Logger LOGGER = Logger.getLogger(DemoSource.class.getName());
    private final Clock clock;
    public DemoSource(Clock clock) { this.clock = clock;
    }
    @Override public WorkspaceData load() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Task> tasks = new ArrayList<>();
        List<Entry> logs = new ArrayList<>();
        String[] titles = {"Final Project PBO", "Laporan Praktikum", "Makalah Matdis", "Review Dataset",
                "Presentasi Kelompok", "Literature Review", "Latihan SQL", "Proposal Penelitian"};
        String[] categories = {"Project", "Practicum", "Writing", "Research"};
        int[] dueHours = {3, 21, 65, -5, 94, 122, 142, 166};
        for (int i = 0; i < titles.length; i++)
            tasks.add(new Task("a" + i, titles[i], categories[i % 4], now.minusDays(35),
            now.plusHours(dueHours[i]), null, 95 - i * 6, 57 - i * 7, 75 + i * 15));
        for (int i = 0; i < 65; i++) {
            LocalDateTime finished = now.minusDays(i / 3 * 3 + (i % 3 == 2 ? 2 : 0));
            String id = "c" + i;
            tasks.add(new Task(id, titles[i % 8] + " · " + (i + 1), categories[i % 4], finished.minusDays(2),
                finished.plusHours(i % 5 == 0 ? -2 : 8), finished, 50, 100, 40 + i % 4 * 15));
            logs.add(new Entry(id, finished.toLocalDate(), Kind.FOCUS, 25 + (i * 31 + 60) % 95));
            logs.add(new Entry(id, finished.toLocalDate(), Kind.TRACKED, 40 + (i * 19) % 70));
            if (i < 30) logs.add(new Entry("a" + i % 8, finished.toLocalDate(), Kind.TRACKED, 15 + i));
        }
        return new WorkspaceData(displayName(), tasks, logs);
    }

    private String displayName() {
        String override = System.getProperty("deadline.rescue.user", "").trim();
        if (!override.isEmpty()) return override;

        Properties settings = new Properties();
        Path file = settingsFile();
        if (Files.isRegularFile(file)) {
            try (var input = Files.newInputStream(file)) {
                settings.load(input);
            } catch (IOException e) {
                LOGGER.warning("Cannot read user.properties: " + e.getMessage());
            }
        }
        String configured = settings.getProperty("displayName", "Student").trim();
        return configured.isEmpty() ? "Student" : configured;
    }

    private Path settingsFile() {
        try {
            Path location = Path.of(DemoSource.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            return Files.isDirectory(location) ? Path.of("user.properties")
                    : location.resolveSibling("user.properties");
        } catch (URISyntaxException | SecurityException e) {
            LOGGER.warning("Cannot locate user.properties: " + e.getMessage());
            return Path.of("user.properties");
        }
    }
}
