package gg.examess.chat;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public final class Scheduler {

    private static final Object lifecycleLock = new Object();
    private static final Set<Task> tasks = ConcurrentHashMap.newKeySet();
    private static MainPaper plugin;
    private static boolean acceptingTasks;

    private Scheduler() {}

    public static void init(MainPaper owner) {
        synchronized (lifecycleLock) {
            plugin = owner;
            acceptingTasks = true;
        }
    }

    public static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    public static Task run(Runnable runnable) {
        return schedule(task -> Bukkit.getGlobalRegionScheduler().run(plugin, ignored -> task.execute()),
                runnable, null, false);
    }

    public static Task runLater(Runnable runnable, long delay) {
        return schedule(task -> Bukkit.getGlobalRegionScheduler()
                .runDelayed(plugin, ignored -> task.execute(), Math.max(1, delay)), runnable, null, false);
    }

    public static Task runTimer(Runnable runnable, long delay, long period) {
        return schedule(task -> Bukkit.getGlobalRegionScheduler()
                .runAtFixedRate(plugin, ignored -> task.execute(), Math.max(1, delay), Math.max(1, period)),
                runnable, null, true);
    }

    public static Task runAt(Location location, Runnable runnable) {
        return runAtLater(location, runnable, 1);
    }

    public static Task runAtLater(Location location, Runnable runnable, long delay) {
        Location origin = location.clone();
        return schedule(task -> Bukkit.getRegionScheduler()
                .runDelayed(plugin, origin, ignored -> task.execute(), Math.max(1, delay)), runnable, null, false);
    }

    public static Task runEntity(Entity entity, Runnable runnable) {
        return runEntity(entity, runnable, null);
    }

    public static Task runEntity(Entity entity, Runnable runnable, Runnable retired) {
        return runEntityLater(entity, runnable, retired, 1);
    }

    public static Task runEntityLater(Entity entity, Runnable runnable, long delay) {
        return runEntityLater(entity, runnable, null, delay);
    }

    public static Task runEntityLater(Entity entity, Runnable runnable, Runnable retired, long delay) {
        return schedule(task -> entity.getScheduler()
                .runDelayed(plugin, ignored -> task.execute(), task::cancel, Math.max(1, delay)),
                runnable, retired, false);
    }

    public static Task runEntityTimer(Entity entity, Runnable runnable, long delay, long period) {
        return schedule(task -> entity.getScheduler()
                .runAtFixedRate(plugin, ignored -> task.execute(), task::cancel,
                        Math.max(1, delay), Math.max(1, period)), runnable, null, true);
    }

    public static Task runAsync(Runnable runnable) {
        return schedule(task -> Bukkit.getAsyncScheduler().runNow(plugin, ignored -> task.execute()),
                runnable, null, false);
    }

    public static Task runAsyncTimer(Runnable runnable, long delay, long period) {
        return schedule(task -> Bukkit.getAsyncScheduler().runAtFixedRate(plugin, ignored -> task.execute(),
                        Math.multiplyExact(Math.max(0, delay), 50),
                        Math.multiplyExact(Math.max(1, period), 50), TimeUnit.MILLISECONDS),
                runnable, null, true);
    }

    private static Task schedule(Function<Task, ScheduledTask> factory, Runnable runnable,
                                 Runnable retired, boolean repeating) {
        Task task = new Task(runnable, retired, repeating);
        synchronized (lifecycleLock) {
            if (!acceptingTasks) {
                task.cancel();
                return task;
            }
            tasks.add(task);
            try {
                task.attach(factory.apply(task));
            } catch (RuntimeException exception) {
                task.cancel();
                throw exception;
            }
        }
        return task;
    }

    public static void cancelAll() {
        ArrayList<Task> pending;
        synchronized (lifecycleLock) {
            acceptingTasks = false;
            pending = new ArrayList<>(tasks);
        }
        pending.forEach(Task::cancel);
    }

    public static final class Task {
        private final Runnable runnable;
        private final Runnable retired;
        private final boolean repeating;
        private ScheduledTask handle;
        private boolean finished;
        private boolean running;

        Task(Runnable runnable, Runnable retired, boolean repeating) {
            this.runnable = runnable;
            this.retired = retired;
            this.repeating = repeating;
        }

        void attach(ScheduledTask scheduledTask) {
            boolean cancel;
            synchronized (this) {
                handle = scheduledTask;
                cancel = finished;
            }
            if (scheduledTask == null) {
                cancel();
            } else if (cancel) {
                scheduledTask.cancel();
            }
        }

        void execute() {
            synchronized (this) {
                if (finished) return;
                running = true;
            }
            try {
                runnable.run();
            } catch (RuntimeException | Error exception) {
                cancel();
                throw exception;
            } finally {
                synchronized (this) {
                    running = false;
                    if (!repeating) finished = true;
                    if (finished) tasks.remove(this);
                }
            }
        }

        public void cancel() {
            ScheduledTask scheduledTask;
            Runnable fallback;
            synchronized (this) {
                if (finished) return;
                finished = true;
                tasks.remove(this);
                scheduledTask = handle;
                fallback = running ? null : retired;
            }
            if (scheduledTask != null) scheduledTask.cancel();
            if (fallback != null) fallback.run();
        }
    }
}
