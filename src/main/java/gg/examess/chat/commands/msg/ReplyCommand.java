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
import gg.examess.chat.managers.VanishManager;

import java.util.UUID;

public class ReplyCommand implements BasicCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.replyConsoleError()));
            return;
        }

        if (args.length < 1) {
            sender.sendMessage(MM.deserialize(cfg.replyInfo()));
            return;
        }

        UUID targetUUID = MsgCommand.lastTarget.get(player.getUniqueId());
        if (targetUUID == null) {
            player.sendMessage(MM.deserialize(cfg.replyNoTarget()));
            return;
        }

        Player target = Bukkit.getPlayer(targetUUID);
        if (target == null || !target.isOnline()) {
            String name = Bukkit.getOfflinePlayer(targetUUID).getName();
            player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                    Placeholder.parsed("player", name != null ? name : targetUUID.toString())));
            return;
        }

        boolean vanished = VanishManager.getInstance().isVanished(target);
        if (vanished) {
            boolean canSeeVanished = player.hasPermission("examess.chat.vanish.see");
            boolean hasActiveDialog = target.getUniqueId().equals(MsgCommand.lastTarget.get(player.getUniqueId()));
            if (!canSeeVanished && !hasActiveDialog) {
                player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                        Placeholder.parsed("player", target.getName())));
                return;
            }
        }

        StringBuilder sb = new StringBuilder();
        for (String arg : args) sb.append(arg).append(" ");
        String message = sb.toString().trim();

        Component toTarget = MM.deserialize(cfg.msgFormatTarget() + " ",
                Placeholder.component("player",
                        Component.text(player.getName())
                                .hoverEvent(Component.text("Написать в ЛС"))
                                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "))
                ),
                Placeholder.parsed("target", target.getName()),
                Placeholder.parsed("message", message));

        Component toPlayer = MM.deserialize(cfg.msgFormatPlayer() + " ",
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("target", target.getName()),
                Placeholder.parsed("message", message));

        target.sendMessage(toTarget);
        player.sendMessage(toPlayer);
        Bukkit.getConsoleSender().sendMessage(toPlayer);

        MsgCommand.lastTarget.put(player.getUniqueId(), target.getUniqueId());
        MsgCommand.lastTarget.put(target.getUniqueId(), player.getUniqueId());
    }
}
