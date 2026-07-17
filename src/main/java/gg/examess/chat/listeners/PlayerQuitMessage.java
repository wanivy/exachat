package gg.examess.chat.listeners;

import gg.examess.chat.MainPaper;
import gg.examess.chat.managers.LuckPermsManager;
import gg.examess.chat.managers.NickAPIOptional;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import gg.examess.chat.MainConfig;

public class PlayerQuitMessage implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public PlayerQuitMessage(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        String format = MainConfig.getInstance().quitMessage();

        Player player = event.getPlayer();

        String parsedFormat = format;
        if (plugin.isPlaceholderApiEnabled()){
            parsedFormat = PlaceholderAPI.setPlaceholders(player, parsedFormat);
        }

        String rawNick = nickAPIOptional.getNickOrName(player);
        if (rawNick == null || rawNick.isEmpty()) {
            rawNick = player.getName();
        }

        String prefix = LuckPermsManager.getInstance().getPlayerPrefix(player);
        String suffix = LuckPermsManager.getInstance().getPlayerSuffix(player);

        Component nickComponent = MM.deserialize(rawNick)
                .hoverEvent(HoverEvent.showText(Component.text("Написать в ЛС")))
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "));

        Component message = MM.deserialize(parsedFormat,
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("prefix", prefix),
                Placeholder.parsed("suffix", suffix));
        event.quitMessage(message);
    }
}
