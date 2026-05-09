package pl.mqsla.mqaio.commands.chat.msg;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;
import pl.mqsla.mqaio.managers.FilterManager;
import pl.mqsla.mqaio.managers.IgnoreManager;
import pl.mqsla.mqaio.managers.VanishManager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MsgCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public static final Map<UUID, UUID> lastTarget = new ConcurrentHashMap<>();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.msgConsoleError()));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(MM.deserialize(cfg.msgInfo()));
            return true;
        }

        Player target = player.getServer().getPlayerExact(args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                    Placeholder.parsed("player", args[0])));
            return true;
        }

        boolean vanished = VanishManager.getInstance().isVanished(target);
        if (vanished) {
            boolean canSeeVanished = player.hasPermission("mqaio.vanish.see");
            boolean hasActiveDialog = target.getUniqueId().equals(lastTarget.get(player.getUniqueId()));
            if (!canSeeVanished && !hasActiveDialog) {
                player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                        Placeholder.parsed("player", args[0])));
                return true;
            }
        }

        if (IgnoreManager.getInstance().isIgnored(target.getUniqueId(), player.getUniqueId())) {
            player.sendMessage(MM.deserialize(cfg.ignoreBlockedSender(),
                    Placeholder.parsed("player", target.getName())));
            return true;
        }

        if (IgnoreManager.getInstance().isIgnored(player.getUniqueId(), target.getUniqueId())) {
            player.sendMessage(MM.deserialize(cfg.ignoreBlockedTarget(),
                    Placeholder.parsed("player", target.getName())));
            return true;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            sb.append(args[i]).append(" ");
        }
        String message = sb.toString().trim();

        FilterManager filter = FilterManager.getInstance();
        if (filter.isEnabled() && filter.isChatTarget() && !player.hasPermission("mqaio.filter.bypass")) {
            String found = filter.findForbiddenSymbol(message);
            if (found != null) {
                player.sendMessage(MM.deserialize(cfg.filterMessage().replace("<symbol>", found)));
                return true;
            }
        }

        Component toTarget = MM.deserialize(cfg.msgFormatTarget() + " ",
                Placeholder.component("player",
                        Component.text(player.getName())
                                .hoverEvent(Component.text("Написать в ЛС"))
                                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "))
                ),
                Placeholder.parsed("target", target.getName()),
                Placeholder.unparsed("message", message));

        Component toPlayer = MM.deserialize(cfg.msgFormatPlayer() + " ",
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("target", target.getName()),
                Placeholder.unparsed("message", message));

        target.sendMessage(toTarget);
        playSound(target, cfg.msgSoundReceiveEnabled(), cfg.msgSoundReceive(), cfg.msgSoundVolume(), cfg.msgSoundPitch());

        player.sendMessage(toPlayer);
        playSound(player, cfg.msgSoundSentEnabled(), cfg.msgSoundSent(), cfg.msgSoundVolume(), cfg.msgSoundPitch());

        Bukkit.getConsoleSender().sendMessage(toPlayer);

        lastTarget.put(player.getUniqueId(), target.getUniqueId());
        lastTarget.put(target.getUniqueId(), player.getUniqueId());

        return true;
    }

    private void playSound(Player player, boolean enabled, String sound, float volume, float pitch) {
        if (!enabled || sound == null) return;
        player.playSound(player.getLocation(), sound, volume, pitch);
    }
}