package gg.examess.chat;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;

import java.util.List;
import java.util.function.Consumer;

public final class PlayerMessages {

    private PlayerMessages() {
    }

    public static void forEachNearby(Location origin, double radius, Consumer<Player> action) {
        World world = origin.getWorld();
        BoundingBox area = BoundingBox.of(origin, radius, radius, radius);
        for (Player recipient : List.copyOf(Bukkit.getOnlinePlayers())) {
            Scheduler.runEntity(recipient, () -> {
                if (recipient.isOnline() && recipient.getWorld().equals(world)
                        && area.overlaps(recipient.getBoundingBox())) {
                    action.accept(recipient);
                }
            });
        }
    }

    public static void forEachWithinRadius(Location origin, double radius, Consumer<Player> action) {
        if (radius < 0) return;
        Location center = origin.clone();
        double radiusSquared = radius * radius;
        for (Player recipient : List.copyOf(Bukkit.getOnlinePlayers())) {
            Scheduler.runEntity(recipient, () -> {
                if (!recipient.isOnline()) return;
                Location location = recipient.getLocation();
                if (location.getWorld().equals(center.getWorld())
                        && location.distanceSquared(center) <= radiusSquared) {
                    action.accept(recipient);
                }
            });
        }
    }
}
