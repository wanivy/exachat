package pl.mqsla.mqaio.chat.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import pl.mqsla.mqaio.chat.MainConfig;

public class PlayerAdvancementDoneMessage implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        if (!MainConfig.getInstance().advancementMessagesEnabled()) return;

        String key = event.getAdvancement().getKey().getKey();
        if (key.startsWith("recipes/")) return;

        Component displayName = event.getAdvancement().displayName();
        String serialized = MM.serialize(displayName);

        event.message(MM.deserialize(
                "[🏆] <#B0CAE8>" + event.getPlayer().getName() + " <reset>получил(-а) новое достижение " + serialized
        ));
    }
}
