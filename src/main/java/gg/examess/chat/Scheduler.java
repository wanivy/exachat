package gg.examess.chat;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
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

    public static Task run(Runnable runnable) {
        return schedule(task -> Bukkit.getGlobalRegionScheduler().run(plugin, ignored -> task.execute()),
                runnable, null, false);
    }

    public static Task runTimer(Runnable runnable, long delay, long period) {
        return schedule(task -> Bukkit.getGlobalRegionScheduler()
                .runAtFixedRate(plugin, ignored -> task.execute(), Math.max(1, delay), Math.max(1, period)),
                runnable, null, true);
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
