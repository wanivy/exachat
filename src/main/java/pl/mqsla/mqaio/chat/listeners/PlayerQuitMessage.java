package pl.mqsla.mqaio.chat.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import pl.mqsla.mqaio.chat.MainConfig;

public class PlayerQuitMessage implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Component message = MM.deserialize(
                MainConfig.getInstance().quitMessage(),
                Placeholder.parsed("player", player.getName())
        );
        event.quitMessage(message);
    }
}
