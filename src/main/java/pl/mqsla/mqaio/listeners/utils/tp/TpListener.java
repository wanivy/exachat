package pl.mqsla.mqaio.listeners.utils.tp;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import pl.mqsla.mqaio.managers.TpToggleManager;

import static org.bukkit.Bukkit.getOnlinePlayers;

public class TpListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        TpToggleManager.getInstance().saveLogoutLocation(player.getUniqueId(), player.getLocation());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onTeleport(PlayerTeleportEvent event) {
        PlayerTeleportEvent.TeleportCause cause = event.getCause();

        if (cause != PlayerTeleportEvent.TeleportCause.SPECTATE) return;

        Player player = event.getPlayer();
        if (player.hasPermission("mqaio.tptoggle.bypass")) return;

        Player spectateTarget = findSpectateTarget(event);
        if (spectateTarget == null) return;

        if (TpToggleManager.getInstance().isTpDisabled(spectateTarget.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    private Player findSpectateTarget(PlayerTeleportEvent event) {
        Location to = event.getTo();
        for (Player p : getOnlinePlayers()) {
            if (p.equals(event.getPlayer())) continue;
            org.bukkit.Location loc = p.getLocation();
            if (loc.getWorld() != null && loc.getWorld().equals(to.getWorld())
                    && Math.abs(loc.getX() - to.getX()) < 0.001
                    && Math.abs(loc.getY() - to.getY()) < 0.001
                    && Math.abs(loc.getZ() - to.getZ()) < 0.001) {
                return p;
            }
        }
        return null;
    }
}