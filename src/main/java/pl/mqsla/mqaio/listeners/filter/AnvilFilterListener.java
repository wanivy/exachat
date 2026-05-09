package pl.mqsla.mqaio.listeners.filter;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import pl.mqsla.mqaio.managers.FilterManager;
import pl.mqsla.mqaio.MainConfig;

public class AnvilFilterListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        FilterManager filter = FilterManager.getInstance();
        if (!filter.isEnabled() || !filter.isAnvilTarget()) return;

        if (!(event.getView().getPlayer() instanceof Player player)) return;
        if (player.hasPermission("mqaio.filter.bypass")) return;

        AnvilInventory inv = event.getInventory();
        String name = inv.getRenameText();
        if (name == null || name.isEmpty()) return;

        String found = filter.findForbiddenSymbol(name);
        if (found == null) return;

        event.setResult(null);

        String msg = MainConfig.getInstance().filterMessage().replace("<symbol>", found);
        player.sendMessage(MM.deserialize(msg));
    }
}
