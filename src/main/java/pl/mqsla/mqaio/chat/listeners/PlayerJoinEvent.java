package pl.mqsla.mqaio.chat.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import pl.mqsla.mqaio.chat.MainPaper;
import pl.mqsla.mqaio.chat.MainConfig;
import pl.mqsla.mqaio.chat.commands.utils.SpawnCommand;

import java.time.Duration;
import java.util.List;

public class PlayerJoinEvent implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final long TITLE_DELAY_TICKS = 20L;

    private final MainPaper plugin;

    public PlayerJoinEvent(MainPaper plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(org.bukkit.event.player.PlayerJoinEvent event) {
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

    private void setJoinMessage(org.bukkit.event.player.PlayerJoinEvent event, Player player, MainConfig cfg, boolean isReturning) {
        String format = isReturning ? cfg.joinMessageReturning() : cfg.joinMessageFirstTime();
        event.joinMessage(MM.deserialize(format, Placeholder.parsed("player", player.getName())));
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