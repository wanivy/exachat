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
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import gg.examess.chat.MainConfig;

public class PlayerAdvancementDoneMessage implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public PlayerAdvancementDoneMessage(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        if (!MainConfig.getInstance().advancementMessagesEnabled()) return;

        String key = event.getAdvancement().getKey().getKey();
        if (key.startsWith("recipes/")) return;

        Player player = event.getPlayer();

        String format = MainConfig.getInstance().advancementFormat();

        String parcedFormat = format;
        if (plugin.isPlaceholderApiEnabled()){
            parcedFormat = PlaceholderAPI.setPlaceholders(player, parcedFormat);
        }

        String rawNick = nickAPIOptional.getNickOrName(player);
        if (rawNick.isEmpty()) {
            rawNick = player.getName();
        }

        String prefix = LuckPermsManager.getInstance().getPlayerPrefix(player); // <prefix>
        String suffix = LuckPermsManager.getInstance().getPlayerSuffix(player); // <suffix>

        Component nickComponent = MM.deserialize(rawNick)
                .hoverEvent(HoverEvent.showText(Component.text("Написать в ЛС")))
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " ")); //<player>

        Component displayName = event.getAdvancement().displayName();
        String serialized = MM.serialize(displayName); // <advancement>


        //event.message(MM.deserialize("[🏆] <#B0CAE8>" + event.getPlayer().getName() + " <reset>получил(-а) новое достижение " + serialized));
        event.message(MM.deserialize(parcedFormat,
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("prefix", prefix),
                Placeholder.parsed("suffix", suffix),
                Placeholder.parsed("advancement", serialized)
        ));
    }
}
