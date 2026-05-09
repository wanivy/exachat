package pl.mqsla.mqaio.listeners.idk;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import pl.mqsla.mqaio.MainConfig;

public class OnPlayerRightClickListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @EventHandler
    public void onPlayerRightClick(PlayerInteractAtEntityEvent event) {
        MainConfig cfg = MainConfig.getInstance();
        if (!cfg.rightClickPlayerEnabled()) return;
        if (!(event.getRightClicked() instanceof Player target)) return;

        Component msg = MM.deserialize(
                cfg.rightClickPlayerMessage(),
                Placeholder.parsed("player", target.getName())
        );
        event.getPlayer().sendActionBar(msg);
    }
}
