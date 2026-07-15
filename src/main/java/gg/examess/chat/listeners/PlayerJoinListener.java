package gg.examess.chat.listeners;

import gg.examess.chat.managers.LuckPermsManager;
import gg.examess.chat.managers.NickAPIOptional;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import gg.examess.chat.MainPaper;
import gg.examess.chat.MainConfig;
import gg.examess.chat.commands.utils.SpawnCommand;
import org.bukkit.event.player.PlayerJoinEvent;

import java.time.Duration;
import java.util.List;

public class PlayerJoinListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final long TITLE_DELAY_TICKS = 20L;

    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public PlayerJoinListener(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        MainConfig cfg = MainConfig.getInstance();

        boolean isReturning = player.hasPlayedBefore();

        setJoinMessage(event, player, cfg, isReturning);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            sendTitle(player, cfg, isReturning);

            if (!isReturning) {
                String raw = cfg.getSpawnLocationRaw();
                if (raw != null && !raw.isBlank()) {
                    SpawnCommand.teleportToSpawn(player, cfg);
                } else if (cfg.autoSpawnEnabled()) {
                    Location spawnLoc = player.getWorld().getSpawnLocation();
                    player.teleport(spawnLoc);
                }
            } else if (cfg.autoSpawnEnabled()) {
                Location spawnLoc = player.getWorld().getSpawnLocation();
                player.teleport(spawnLoc);
            }
        }, TITLE_DELAY_TICKS);

        if (isReturning) {
            sendNewsLine(player, cfg);
            playJoinSound(player, cfg.soundReturningEnabled(), cfg.soundReturning(), cfg);
        } else {
            sendTutorial(player, cfg);
            playJoinSound(player, cfg.soundFirstTimeEnabled(), cfg.soundFirstTime(), cfg);
        }
    }

    private void setJoinMessage(PlayerJoinEvent event, Player player, MainConfig cfg, boolean isReturning) {
        String format = isReturning ? cfg.joinMessageReturning() : cfg.joinMessageFirstTime();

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
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + ""));

        Component message = MM.deserialize(parsedFormat,
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("prefix", prefix),
                Placeholder.parsed("suffix", suffix));

        event.joinMessage(message);
    }

    private void sendTitle(Player player, MainConfig cfg, boolean isReturning) {
        boolean enabled = isReturning ? cfg.titleReturningEnabled() : cfg.titleFirstTimeEnabled();
        if (!enabled) return;

        String mainText = isReturning ? cfg.titleReturningMain() : cfg.titleFirstTimeMain();
        String subText = isReturning ? cfg.titleReturningSubtitle() : cfg.titleFirstTimeSubtitle();

        Component title = MM.deserialize(mainText, Placeholder.parsed("player", player.getName()));
        Component subtitle = MM.deserialize(subText, Placeholder.parsed("player", player.getName()));

        player.showTitle(Title.title(
                title,
                subtitle,
                Title.Times.times(
                        Duration.ofSeconds(cfg.titleFadeIn()),
                        Duration.ofSeconds(cfg.titleStay()),
                        Duration.ofSeconds(cfg.titleFadeOut())
                )
        ));
    }

    private void sendNewsLine(Player player, MainConfig cfg) {
        if (!cfg.newsLineEnabled()) return;

        List<String> lines = cfg.newsLineMessages();
        long delay = cfg.newsLineDelayTicks();

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (String line : lines) {
                player.sendMessage(MM.deserialize(line));
            }
        }, delay);
    }

    private void sendTutorial(Player player, MainConfig cfg) {
        if (!cfg.tutorialEnabled()) return;

        for (String line : cfg.tutorialLines()) {
            player.sendMessage(MM.deserialize(line, Placeholder.parsed("player", player.getName())));
        }
    }

    private void playJoinSound(Player player, boolean enabled, String soundName, MainConfig cfg) {
        if (!enabled || soundName == null || soundName.isEmpty()) return;
        player.playSound(player.getLocation(), soundName, cfg.soundVolume(), cfg.soundPitch());
    }
}