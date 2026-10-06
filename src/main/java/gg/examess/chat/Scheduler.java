package gg.examess.chat;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.TimeUnit;

public class Scheduler {

    private static final boolean isFolia = foliaDetect();

    private static boolean foliaDetect() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static boolean isFolia() {
        return isFolia;
    }

    public static void run(Runnable runnable) {
        if (isFolia)
            Bukkit.getGlobalRegionScheduler()
                    .execute(MainPaper.plugin, runnable);
        else
            Bukkit.getScheduler().runTask(MainPaper.plugin, runnable);
    }

    public static Task runLater(Runnable runnable, long delay) {
        if (isFolia)
            return new Task(Bukkit.getGlobalRegionScheduler()
                    .runDelayed(MainPaper.plugin, t -> runnable.run(), delay < 1 ? 1 : delay));
        else
            return new Task(Bukkit.getScheduler().runTaskLater(MainPaper.plugin, runnable, delay));
    }

    public static Task runTimer(Runnable runnable, long delay, long period) {
        if (isFolia)
            return new Task(Bukkit.getGlobalRegionScheduler()
                    .runAtFixedRate(MainPaper.plugin, t -> runnable.run(),
                            delay < 1 ? 1 : delay, period < 1 ? 1 : period));
        else
            return new Task(Bukkit.getScheduler().runTaskTimer(MainPaper.plugin, runnable, delay, period));
    }

    public static void runAt(Location loc, Runnable runnable) {
        if (isFolia)
            Bukkit.getRegionScheduler().execute(MainPaper.plugin, loc, runnable);
        else
            Bukkit.getScheduler().runTask(MainPaper.plugin, runnable);
    }

    public static Task runAtLater(Location loc, Runnable runnable, long delay) {
        if (isFolia)
            return new Task(Bukkit.getRegionScheduler()
                    .runDelayed(MainPaper.plugin, loc, t -> runnable.run(), delay < 1 ? 1 : delay));
        else
            return new Task(Bukkit.getScheduler().runTaskLater(MainPaper.plugin, runnable, delay));
    }

    public static void runEntity(Entity entity, Runnable runnable) {
        if (isFolia)
            entity.getScheduler().execute(MainPaper.plugin, runnable, null, 1L);
        else
            Bukkit.getScheduler().runTask(MainPaper.plugin, runnable);
    }

    public static Task runEntityLater(Entity entity, Runnable runnable, long delay) {
        if (isFolia)
            return new Task(entity.getScheduler()
                    .runDelayed(MainPaper.plugin, t -> runnable.run(), null, delay < 1 ? 1 : delay));
        else
            return new Task(Bukkit.getScheduler().runTaskLater(MainPaper.plugin, runnable, delay));
    }

    public static Task runEntityTimer(Entity entity, Runnable runnable, long delay, long period) {
        if (isFolia)
            return new Task(entity.getScheduler()
                    .runAtFixedRate(MainPaper.plugin, t -> runnable.run(), null,
                            delay < 1 ? 1 : delay, period < 1 ? 1 : period));
        else
            return new Task(Bukkit.getScheduler().runTaskTimer(MainPaper.plugin, runnable, delay, period));
    }

    public static void runAsync(Runnable runnable) {
        if (isFolia)
            Bukkit.getAsyncScheduler().runNow(MainPaper.plugin, t -> runnable.run());
        else
            Bukkit.getScheduler().runTaskAsynchronously(MainPaper.plugin, runnable);
    }

    public static Task runAsyncTimer(Runnable runnable, long delay, long period) {
        if (isFolia)
            return new Task(Bukkit.getAsyncScheduler()
                    .runAtFixedRate(MainPaper.plugin, t -> runnable.run(),
                            (delay < 1 ? 1 : delay) * 50, (period < 1 ? 1 : period) * 50,
                            TimeUnit.MILLISECONDS));
        else
            return new Task(Bukkit.getScheduler()
                    .runTaskTimerAsynchronously(MainPaper.plugin, runnable, delay, period));
    }

    public static void cancelAll() {
        if (isFolia) {
            Bukkit.getGlobalRegionScheduler().cancelTasks(MainPaper.plugin);
            Bukkit.getAsyncScheduler().cancelTasks(MainPaper.plugin);
        } else {
            Bukkit.getScheduler().cancelTasks(MainPaper.plugin);
        }
    }

    public static class Task {
        private Object foliaTask;
        private BukkitTask bukkitTask;

        Task(Object foliaTask) {
            this.foliaTask = foliaTask;
        }

        Task(BukkitTask bukkitTask) {
            this.bukkitTask = bukkitTask;
        }

        public void cancel() {
            if (foliaTask != null)
                ((ScheduledTask) foliaTask).cancel();
            else if (bukkitTask != null)
                bukkitTask.cancel();
        }
    }
}