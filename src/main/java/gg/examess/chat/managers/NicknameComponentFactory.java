package gg.examess.chat.managers;

import gg.examess.chat.managers.ext.apis.NickAPIOptional;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;

import java.util.List;

public class NicknameComponentFactory {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public static Component build(NickAPIOptional nickAPIOptional, Player player, String color,
                                  List<String> hoverLines, boolean placeholdersEnabled) {
        String rawNick = nickAPIOptional.getNickOrName(player);
        if (rawNick == null || rawNick.isEmpty()) {
            rawNick = player.getName();
        }

        return MM.deserialize(color + rawNick)
                .hoverEvent(HoverEvent.showText(buildHoverText(player, hoverLines, placeholdersEnabled)))
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "));
    }

    private static Component buildHoverText(Player player, List<String> lines, boolean placeholdersEnabled) {
        Component result = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (placeholdersEnabled) {
                line = PlaceholderAPI.setPlaceholders(player, line);
            }
            result = result.append(MM.deserialize(line));
            if (i < lines.size() - 1) {
                result = result.append(Component.newline());
            }
        }
        return result;
    }
}