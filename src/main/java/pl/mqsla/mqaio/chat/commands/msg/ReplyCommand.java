package pl.mqsla.mqaio.chat.commands.msg;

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
import pl.mqsla.mqaio.chat.MainConfig;
import pl.mqsla.mqaio.chat.managers.VanishManager;

import java.util.UUID;

public class ReplyCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.replyConsoleError()));
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(MM.deserialize(cfg.replyInfo()));
            return true;
        }

        UUID targetUUID = MsgCommand.lastTarget.get(player.getUniqueId());
        if (targetUUID == null) {
            player.sendMessage(MM.deserialize(cfg.replyNoTarget()));
            return true;
        }

        Player target = Bukkit.getPlayer(targetUUID);
        if (target == null || !target.isOnline()) {
            String name = Bukkit.getOfflinePlayer(targetUUID).getName();
            player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                    Placeholder.parsed("player", name != null ? name : targetUUID.toString())));
            return true;
        }

        boolean vanished = VanishManager.getInstance().isVanished(target);
        if (vanished) {
            boolean canSeeVanished = player.hasPermission("mqaio.vanish.see");
            boolean hasActiveDialog = target.getUniqueId().equals(MsgCommand.lastTarget.get(player.getUniqueId()));
            if (!canSeeVanished && !hasActiveDialog) {
                player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                        Placeholder.parsed("player", target.getName())));
                return true;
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

        return true;
    }
}