package gg.examess.chat.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;

public class NicknameComponentFactory {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public static Component build(NickAPIOptional nickAPIOptional, Player player, String color) {
        String rawNick = nickAPIOptional.getNickOrName(player);
        if (rawNick == null || rawNick.isEmpty()) {
            rawNick = player.getName();
        }

        return MM.deserialize(color + rawNick)
                .hoverEvent(HoverEvent.showText(Component.text("Написать в ЛС")))
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "));
    }
}