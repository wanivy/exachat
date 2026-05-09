package pl.mqsla.mqaio.listeners.filter;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import pl.mqsla.mqaio.managers.FilterManager;
import pl.mqsla.mqaio.MainConfig;

public class SignFilterListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        FilterManager filter = FilterManager.getInstance();
        if (!filter.isEnabled() || !filter.isSignTarget()) return;

        Player player = event.getPlayer();
        if (player.hasPermission("mqaio.filter.bypass")) return;

        for (int i = 0; i < event.lines().size(); i++) {
            String line = PLAIN.serialize(event.line(i));
            String found = filter.findForbiddenSymbol(line);
            if (found != null) {
                event.setCancelled(true);
                String msg = MainConfig.getInstance().filterMessage().replace("<symbol>", found);
                player.sendMessage(MM.deserialize(msg));
                return;
            }
        }
    }
}
