package gg.examess.chat.commands.msg;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;
import gg.examess.chat.managers.IgnoreManager;
import gg.examess.chat.managers.VanishManager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MsgCommand implements BasicCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public static final Map<UUID, UUID> lastTarget = new ConcurrentHashMap<>();

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.msgConsoleError()));
            return;
        }

        if (args.length < 2) {
            sender.sendMessage(MM.deserialize(cfg.msgInfo()));
            return;
        }

        Player target = player.getServer().getPlayerExact(args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                    Placeholder.parsed("player", args[0])));
            return;
        }

        boolean vanished = VanishManager.getInstance().isVanished(target);
        if (vanished) {
            boolean canSeeVanished = player.hasPermission("examess.chat.vanish.see");
            boolean hasActiveDialog = target.getUniqueId().equals(lastTarget.get(player.getUniqueId()));
            if (!canSeeVanished && !hasActiveDialog) {
                player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                        Placeholder.parsed("player", args[0])));
                return;
            }
        }

        if (IgnoreManager.getInstance().isIgnored(target.getUniqueId(), player.getUniqueId())) {
            player.sendMessage(MM.deserialize(cfg.ignoreBlockedSender(),
                    Placeholder.parsed("player", target.getName())));
            return;
        }

        if (IgnoreManager.getInstance().isIgnored(player.getUniqueId(), target.getUniqueId())) {
            player.sendMessage(MM.deserialize(cfg.ignoreBlockedTarget(),
                    Placeholder.parsed("player", target.getName())));
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            sb.append(args[i]).append(" ");
        }
        String message = sb.toString().trim();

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
    }

    private void playSound(Player player, boolean enabled, String sound, float volume, float pitch) {
        if (!enabled || sound == null) return;
        player.playSound(player.getLocation(), sound, volume, pitch);
    }
}
