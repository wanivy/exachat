package pl.mqsla.mqaio.chat.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import pl.mqsla.mqaio.chat.MainConfig;

public class PlayerDeathMessage implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!MainConfig.getInstance().deathMessagesEnabled()) return;

        Component original = event.deathMessage();
        if (original == null) return;

        String serialized = MM.serialize(original);
        event.deathMessage(MM.deserialize("[💀] <#B0CAE8>" + serialized));
    }
}
