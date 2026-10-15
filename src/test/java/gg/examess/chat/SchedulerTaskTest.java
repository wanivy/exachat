package gg.examess.chat;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerTaskTest {

    @Test
    void retiredEntityCompletesFallbackOnceWithoutRunning() {
        AtomicInteger executed = new AtomicInteger();
        AtomicInteger retired = new AtomicInteger();
        Scheduler.Task task = new Scheduler.Task(executed::incrementAndGet, retired::incrementAndGet, false);

        task.attach(null);
        task.cancel();
        task.execute();

        assertEquals(0, executed.get());
        assertEquals(1, retired.get());
    }

    @Test
    void cancellationBeforeHandleIsReturnedCancelsLateHandle() {
        AtomicInteger cancelled = new AtomicInteger();
        AtomicInteger executed = new AtomicInteger();
        Scheduler.Task task = new Scheduler.Task(executed::incrementAndGet, null, false);

        task.cancel();
        task.attach(handle(cancelled));
        task.execute();

        assertEquals(1, cancelled.get());
        assertEquals(0, executed.get());
    }

    @Test
    void immediateAsyncCompletionDoesNotLeaveAnAttachedTaskAlive() {
        AtomicInteger cancelled = new AtomicInteger();
        AtomicInteger executed = new AtomicInteger();
        AtomicInteger retired = new AtomicInteger();
        Scheduler.Task task = new Scheduler.Task(executed::incrementAndGet, retired::incrementAndGet, false);

        task.execute();
        task.attach(handle(cancelled));
        task.cancel();
        task.execute();

        assertEquals(1, executed.get());
        assertEquals(1, cancelled.get());
        assertEquals(0, retired.get());
    }

    @Test
    void repeatingTaskRunsUntilCancelled() {
        AtomicInteger cancelled = new AtomicInteger();
        AtomicInteger executed = new AtomicInteger();
        Scheduler.Task task = new Scheduler.Task(executed::incrementAndGet, null, true);
        task.attach(handle(cancelled));

        task.execute();
        task.execute();
        task.cancel();
        task.execute();
        task.cancel();

        assertEquals(2, executed.get());
        assertEquals(1, cancelled.get());
    }

    @Test
    void cancellationDuringExecutionDoesNotAlsoRunRetiredCallback() throws Exception {
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger retired = new AtomicInteger();
        AtomicInteger cancelled = new AtomicInteger();
        Scheduler.Task task = new Scheduler.Task(() -> {
            entered.countDown();
            try {
                assertTrue(release.await(5, TimeUnit.SECONDS));
            } catch (InterruptedException exception) {
                throw new AssertionError(exception);
            }
        }, retired::incrementAndGet, false);
        task.attach(handle(cancelled));

        Thread runner = Thread.startVirtualThread(task::execute);
        try {
            assertTrue(entered.await(5, TimeUnit.SECONDS));
            task.cancel();
        } finally {
            release.countDown();
            runner.join(5000);
        }

        assertFalse(runner.isAlive());
        assertEquals(1, cancelled.get());
        assertEquals(0, retired.get());
    }

    @Test
    void failingRepeatingTaskStopsInsteadOfLeaking() {
        AtomicInteger cancelled = new AtomicInteger();
        AtomicInteger retired = new AtomicInteger();
        Scheduler.Task task = new Scheduler.Task(() -> {
            throw new IllegalStateException("failed");
        }, retired::incrementAndGet, true);
        task.attach(handle(cancelled));

        assertThrows(IllegalStateException.class, task::execute);
        assertDoesNotThrow(task::execute);
        assertEquals(1, cancelled.get());
        assertEquals(0, retired.get());
    }

    private static ScheduledTask handle(AtomicInteger cancelled) {
        return (ScheduledTask) Proxy.newProxyInstance(ScheduledTask.class.getClassLoader(),
                new Class<?>[]{ScheduledTask.class}, (proxy, method, args) -> {
                    if (method.getName().equals("cancel")) {
                        cancelled.incrementAndGet();
                        return null;
                    }
                    throw new AssertionError("Unexpected task operation: " + method.getName());
                });
    }
}
