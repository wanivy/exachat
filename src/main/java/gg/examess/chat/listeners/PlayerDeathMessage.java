package gg.examess.chat.listeners;

import gg.examess.chat.MainPaper;
import gg.examess.chat.managers.LuckPermsManager;
import gg.examess.chat.managers.NickAPIOptional;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import gg.examess.chat.MainConfig;

public class PlayerDeathMessage implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public PlayerDeathMessage(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!MainConfig.getInstance().deathMessagesEnabled()) return;

        Component original = event.deathMessage();
        if (original == null) return;

        Player victim = event.getEntity();

        String rawVictimNick = nickAPIOptional.getNickOrName(victim);
        if (rawVictimNick == null || rawVictimNick.isEmpty()) {
            rawVictimNick = victim.getName();
        }

        String victimPrefix = LuckPermsManager.getInstance().getPlayerPrefix(victim);
        String victimSuffix = LuckPermsManager.getInstance().getPlayerSuffix(victim);

        String victimFormat = MainConfig.getInstance().victimDeathFormat();
        if (plugin.isPlaceholderApiEnabled()) {
            victimFormat = PlaceholderAPI.setPlaceholders(victim, victimFormat);
        }

        Component victimNickComponent = MM.deserialize(rawVictimNick)
                .hoverEvent(HoverEvent.showText(Component.text("Написать в ЛС")))
                .clickEvent(ClickEvent.suggestCommand("/msg " + victim.getName() + " "));

        Component fullVictimComponent = MM.deserialize(victimFormat,
                Placeholder.component("player", victimNickComponent),
                Placeholder.parsed("prefix", victimPrefix),
                Placeholder.parsed("suffix", victimSuffix));

        Component processedMessage = original.replaceText(TextReplacementConfig.builder()
                .matchLiteral(victim.getName())
                .replacement(fullVictimComponent)
                .build());

        Player killer = victim.getKiller();
        if (killer != null) {
            String killerFormat = MainConfig.getInstance().killerDeathFormat();
            if (plugin.isPlaceholderApiEnabled()) {
                killerFormat = PlaceholderAPI.setPlaceholders(killer, killerFormat);
            }

            String rawKillerNick = nickAPIOptional.getNickOrName(killer);
            if (rawKillerNick == null || rawKillerNick.isEmpty()) {
                rawKillerNick = killer.getName();
            }

            String killerPrefix = LuckPermsManager.getInstance().getPlayerPrefix(killer);
            String killerSuffix = LuckPermsManager.getInstance().getPlayerSuffix(killer);

            Component killerNickComponent = MM.deserialize(rawKillerNick)
                    .hoverEvent(HoverEvent.showText(Component.text("Написать в ЛС")))
                    .clickEvent(ClickEvent.suggestCommand("/msg " + killer.getName() + " "));

            Component fullKillerComponent = MM.deserialize(killerFormat,
                    Placeholder.component("player", killerNickComponent),
                    Placeholder.parsed("prefix", killerPrefix),
                    Placeholder.parsed("suffix", killerSuffix));

            processedMessage = processedMessage.replaceText(TextReplacementConfig.builder()
                    .matchLiteral(killer.getName())
                    .replacement(fullKillerComponent)
                    .build());
        }

        String deathFormat = MainConfig.getInstance().deathFormat();
        if (plugin.isPlaceholderApiEnabled()) {
            deathFormat = PlaceholderAPI.setPlaceholders(victim, deathFormat);
        }

        event.deathMessage(MM.deserialize(deathFormat, Placeholder.component("message", processedMessage)));
    }
}
