package gg.examess.chat.listeners.idk;

import gg.examess.chat.Permissions;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;

public class PlayerSpamKickEvent implements Listener {

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        boolean isSpamKick = false;

        if (event.reason() instanceof TranslatableComponent translatable) {
            if (translatable.key().equals("disconnect.spam")) {
                isSpamKick = true;
            }
        }

        if (!isSpamKick) {
            String plainReason = PlainTextComponentSerializer.plainText().serialize(event.reason());
            if (plainReason.contains("Kicked for spamming") || plainReason.contains("disconnect.spam")) {
                isSpamKick = true;
            }
        }

        if (isSpamKick && event.getPlayer().hasPermission(Permissions.BYPASS_KICK)) {
            event.setCancelled(true);
        }
    }
}