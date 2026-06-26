package pl.mqsla.mqaio.chat.managers;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import pl.mqsla.mqaio.chat.MainConfig;
import pl.mqsla.mqaio.chat.MainPaper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementManager {

    private static AnnouncementManager instance;

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final List<BukkitTask> tasks = new ArrayList<>();

    private AnnouncementManager() {}

    public static AnnouncementManager getInstance() {
        if (instance == null) instance = new AnnouncementManager();
        return instance;
    }

    public void start(MainPaper plugin) {
        cancelAll();
        List<AnnouncementEntry> entries = MainConfig.getInstance().announcementEntries();
        for (AnnouncementEntry entry : entries) {
            if (!entry.enabled()) continue;
            CronExpression cron = CronExpression.parse(entry.cron());
            if (cron == null) {
                plugin.getLogger().warning("[Announcements] Неверное cron-выражение: \"" + entry.cron() + "\" для задачи \"" + entry.name() + "\" — задача пропущена.");
                continue;
            }

            final int[] lastExecutedMinute = {-1};

            BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
                LocalDateTime now = LocalDateTime.now();
                if (now.getMinute() != lastExecutedMinute[0] && cron.matches(now)) {
                    lastExecutedMinute[0] = now.getMinute();
                    Bukkit.getScheduler().runTask(plugin, () ->
                            Bukkit.broadcast(MM.deserialize(entry.message()))
                    );
                }
            }, 0L, 20L * 30L);
            tasks.add(task);
        }
    }

    public void cancelAll() {
        for (BukkitTask task : tasks) {
            task.cancel();
        }
        tasks.clear();
    }

    public record AnnouncementEntry(String name, String message, String cron, boolean enabled) {}

    private static class CronExpression {
        private final String minuteExpr;
        private final String hourExpr;
        private final String dayOfMonthExpr;
        private final String monthExpr;
        private final String dayOfWeekExpr;

        private CronExpression(String minuteExpr, String hourExpr, String dayOfMonthExpr, String monthExpr, String dayOfWeekExpr) {
            this.minuteExpr = minuteExpr;
            this.hourExpr = hourExpr;
            this.dayOfMonthExpr = dayOfMonthExpr;
            this.monthExpr = monthExpr;
            this.dayOfWeekExpr = dayOfWeekExpr;
        }

        static CronExpression parse(String raw) {
            if (raw == null || raw.isBlank()) return null;
            try {
                String clean = raw.replaceAll("#.*", "").trim();
                String[] parts = clean.split("\\s+");
                if (parts.length != 5) return null;

                int[][] ranges = {{0, 59}, {0, 23}, {1, 31}, {1, 12}, {0, 6}};
                for (int i = 0; i < 5; i++) {
                    if (!isValidField(parts[i], ranges[i][0], ranges[i][1])) return null;
                }

                return new CronExpression(parts[0], parts[1], parts[2], parts[3], parts[4]);
            } catch (Exception e) {
                return null;
            }
        }

        private static boolean isValidField(String expr, int min, int max) {
            if (expr == null || expr.isBlank()) return false;
            if (expr.equals("*")) return true;

            if (expr.startsWith("*/")) {
                String stepStr = expr.substring(2).trim();
                if (stepStr.isEmpty()) return false;
                try {
                    int step = Integer.parseInt(stepStr);
                    return step > 0;
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            if (expr.contains("/")) {
                String[] slashParts = expr.split("/", 2);
                if (slashParts.length != 2 || slashParts[0].isBlank() || slashParts[1].isBlank()) return false;
                String[] bounds = slashParts[0].split("-", 2);
                if (bounds.length != 2) return false;
                try {
                    Integer.parseInt(bounds[0].trim());
                    Integer.parseInt(bounds[1].trim());
                    int step = Integer.parseInt(slashParts[1].trim());
                    return step > 0;
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            if (expr.contains(",")) {
                for (String part : expr.split(",")) {
                    if (!isValidField(part.trim(), min, max)) return false;
                }
                return true;
            }

            if (expr.contains("-")) {
                String[] bounds = expr.split("-", 2);
                if (bounds.length != 2 || bounds[0].isBlank() || bounds[1].isBlank()) return false;
                try {
                    int lo = Integer.parseInt(bounds[0].trim());
                    int hi = Integer.parseInt(bounds[1].trim());
                    return lo <= hi && lo >= min && hi <= max;
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            try {
                int val = Integer.parseInt(expr.trim());
                return val >= min && val <= max;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        boolean matches(LocalDateTime dt) {
            return matchesField(minuteExpr, dt.getMinute(), 0, 59)
                    && matchesField(hourExpr, dt.getHour(), 0, 23)
                    && matchesField(dayOfMonthExpr, dt.getDayOfMonth(), 1, 31)
                    && matchesField(monthExpr, dt.getMonthValue(), 1, 12)
                    && matchesField(dayOfWeekExpr, dt.getDayOfWeek().getValue() % 7, 0, 6);
        }

        private boolean matchesField(String expr, int value, int min, int max) {
            try {
                if (expr.equals("*")) return true;

                if (expr.startsWith("*/")) {
                    int step = Integer.parseInt(expr.substring(2).trim());
                    return step > 0 && (value - min) % step == 0;
                }

                if (expr.contains("-") && expr.contains("/")) {
                    String[] rangeParts = expr.split("/", 2);
                    String[] bounds = rangeParts[0].split("-", 2);
                    int rangeMin = Integer.parseInt(bounds[0].trim());
                    int rangeMax = Integer.parseInt(bounds[1].trim());
                    int step = Integer.parseInt(rangeParts[1].trim());
                    if (value < rangeMin || value > rangeMax) return false;
                    return step > 0 && (value - rangeMin) % step == 0;
                }

                if (expr.contains(",")) {
                    for (String part : expr.split(",")) {
                        if (matchesField(part.trim(), value, min, max)) return true;
                    }
                    return false;
                }

                if (expr.contains("-")) {
                    String[] bounds = expr.split("-", 2);
                    int lo = Integer.parseInt(bounds[0].trim());
                    int hi = Integer.parseInt(bounds[1].trim());
                    return value >= lo && value <= hi;
                }

                return Integer.parseInt(expr.trim()) == value;
            } catch (Exception e) {
                return false;
            }
        }
    }
}