package gg.examess.chat;

import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class PlayerMessagesTest {

    private final List<Player> players = new ArrayList<>();
    private final Queue<Runnable> pending = new ArrayDeque<>();
    private Player activePlayer;
    private Server previousServer;

    @BeforeEach
    void setUp() throws Exception {
        Field server = Bukkit.class.getDeclaredField("server");
        server.setAccessible(true);
        previousServer = (Server) server.get(null);
        server.set(null, proxy(Server.class, (ignored, method, args) -> {
            if (method.getName().equals("getOnlinePlayers")) return players;
            throw new AssertionError("Unexpected server access: " + method.getName());
        }));
        Scheduler.init(null);
    }

    @AfterEach
    void tearDown() throws Exception {
        Scheduler.cancelAll();
        Field server = Bukkit.class.getDeclaredField("server");
        server.setAccessible(true);
        server.set(null, previousServer);
    }

    @Test
    void sphericalRoutingUsesEachRecipientsRegionAndSnapshotsOrigin() {
        World world = world();
        World otherWorld = world();
        Player boundary = player(new Location(world, 3, 4, 0), box(3, 4, 0), true);
        player(new Location(world, 4, 4, 0), box(4, 4, 0), true);
        player(new Location(otherWorld, 0, 0, 0), box(0, 0, 0), true);
        player(new Location(world, 0, 0, 0), box(0, 0, 0), false);
        Location origin = new Location(world, 0, 0, 0);
        List<Player> received = new ArrayList<>();

        PlayerMessages.forEachWithinRadius(origin, 5, recipient -> {
            assertSame(recipient, activePlayer);
            received.add(recipient);
        });
        origin.setWorld(otherWorld);
        origin.setX(1000);

        assertTrue(received.isEmpty());
        assertEquals(4, pending.size());
        drain();
        assertEquals(List.of(boundary), received);
    }

    @Test
    void nearbyRoutingUsesBoundingBoxOverlapAcrossRegionsAndWorldIsolation() {
        World world = world();
        World otherWorld = world();
        Player overlapping = player(new Location(world, 5.2, 0, 0),
                new BoundingBox(4.9, 0, -0.3, 5.5, 1.8, 0.3), true);
        Player diagonal = player(new Location(world, 4.5, 0, 4.5), box(4.5, 0, 4.5), true);
        player(new Location(world, 5.3, 0, 0),
                new BoundingBox(5, 0, -0.3, 5.6, 1.8, 0.3), true);
        player(new Location(otherWorld, 0, 0, 0), box(0, 0, 0), true);
        Location origin = new Location(world, 0, 0, 0);
        List<Player> received = new ArrayList<>();

        PlayerMessages.forEachNearby(origin, 5, recipient -> {
            assertSame(recipient, activePlayer);
            received.add(recipient);
        });
        origin.setX(1000);
        origin.setWorld(otherWorld);

        assertTrue(received.isEmpty());
        drain();
        assertEquals(List.of(overlapping, diagonal), received);
    }

    @Test
    void routingChecksRecipientLocationWhenTheirRegionExecutes() {
        World world = world();
        Location position = new Location(world, 1, 0, 0);
        player(position, box(1, 0, 0), true);
        List<Player> received = new ArrayList<>();

        PlayerMessages.forEachWithinRadius(new Location(world, 0, 0, 0), 5, received::add);
        position.setX(100);
        drain();

        assertTrue(received.isEmpty());
    }

    @Test
    void negativeSphericalRadiusDoesNotDeliverOrSchedule() {
        World world = world();
        player(new Location(world, 0, 0, 0), box(0, 0, 0), true);

        PlayerMessages.forEachWithinRadius(new Location(world, 0, 0, 0), -1,
                ignored -> fail("Negative radius must not deliver"));

        assertTrue(pending.isEmpty());
    }

    private void drain() {
        while (!pending.isEmpty()) pending.remove().run();
    }

    private World world() {
        return proxy(World.class, (ignored, method, args) -> {
            throw new AssertionError("Unexpected world access: " + method.getName());
        });
    }

    private Player player(Location location, BoundingBox boundingBox, boolean online) {
        Player[] holder = new Player[1];
        EntityScheduler scheduler = proxy(EntityScheduler.class, (ignored, method, args) -> {
            assertEquals("runDelayed", method.getName());
            assertEquals(1L, args[3]);
            @SuppressWarnings("unchecked")
            Consumer<ScheduledTask> callback = (Consumer<ScheduledTask>) args[1];
            ScheduledTask task = proxy(ScheduledTask.class, (handle, operation, parameters) -> {
                if (operation.getName().equals("cancel")) return null;
                throw new AssertionError("Unexpected task access: " + operation.getName());
            });
            pending.add(() -> {
                assertNull(activePlayer);
                activePlayer = holder[0];
                try {
                    callback.accept(task);
                } finally {
                    activePlayer = null;
                }
            });
            return task;
        });
        holder[0] = proxy(Player.class, (current, method, args) -> {
            if (method.getName().equals("getScheduler")) return scheduler;
            assertSame(current, activePlayer, "Player state read outside its owning region");
            return switch (method.getName()) {
                case "isOnline" -> online;
                case "getWorld" -> location.getWorld();
                case "getLocation" -> location.clone();
                case "getBoundingBox" -> boundingBox.clone();
                default -> throw new AssertionError("Unexpected player access: " + method.getName());
            };
        });
        players.add(holder[0]);
        return holder[0];
    }

    private static BoundingBox box(double x, double y, double z) {
        return new BoundingBox(x - 0.3, y, z - 0.3, x + 0.3, y + 1.8, z + 0.3);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (method.getName()) {
                            case "equals" -> proxy == args[0];
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "toString" -> type.getSimpleName() + "@" + System.identityHashCode(proxy);
                            default -> throw new AssertionError(method.getName());
                        };
                    }
                    return handler.invoke(proxy, method, args);
                }));
    }
}
