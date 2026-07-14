package gg.examess.chat.commands.msg;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;
import gg.examess.chat.managers.IgnoreManager;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class IgnoreCommand implements BasicCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.ignoreConsoleError()));
            return;
        }

        if (args.length == 0) {
            Set<UUID> ignored = IgnoreManager.getInstance().getIgnored(player.getUniqueId());
            if (ignored.isEmpty()) {
                player.sendMessage(MM.deserialize(cfg.ignoreListEmpty()));
            } else {
                player.sendMessage(MM.deserialize(cfg.ignoreListHeader()));
                for (UUID uid : ignored) {
                    Player p = Bukkit.getPlayer(uid);
                    String name;
                    if (p != null) {
                        name = p.getName();
                    } else {
                        String offlineName = Bukkit.getOfflinePlayer(uid).getName();
                        name = offlineName != null ? offlineName : uid.toString();
                    }
                    player.sendMessage(MM.deserialize(cfg.ignoreListEntry(),
                            Placeholder.parsed("player", name)));
                }
            }
            return;
        }

        String targetName = args[0];

        if (targetName.equalsIgnoreCase(player.getName())) {
            player.sendMessage(MM.deserialize(cfg.ignoreSelf()));
            return;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            IgnoreManager mgr = IgnoreManager.getInstance();
            UUID pid = player.getUniqueId();

            org.bukkit.OfflinePlayer offlineTarget = java.util.Arrays.stream(Bukkit.getOfflinePlayers())
                    .filter(op -> targetName.equalsIgnoreCase(op.getName()))
                    .findFirst()
                    .orElse(null);

            if (offlineTarget == null) {
                player.sendMessage(MM.deserialize(cfg.ignoreNotFound(),
                        Placeholder.parsed("player", targetName)));
                return;
            }

            UUID tid = offlineTarget.getUniqueId();
            if (mgr.isIgnored(pid, tid)) {
                mgr.unignore(pid, tid);
                player.sendMessage(MM.deserialize(cfg.ignoreRemoved(),
                        Placeholder.parsed("player", Objects.requireNonNull(offlineTarget.getName()))));
            } else {
                player.sendMessage(MM.deserialize(cfg.ignoreNotFound(),
                        Placeholder.parsed("player", targetName)));
            }
            return;
        }

        IgnoreManager mgr = IgnoreManager.getInstance();
        UUID pid = player.getUniqueId();
        UUID tid = target.getUniqueId();

        if (mgr.isIgnored(pid, tid)) {
            mgr.unignore(pid, tid);
            player.sendMessage(MM.deserialize(cfg.ignoreRemoved(),
                    Placeholder.parsed("player", target.getName())));
        } else {
            mgr.ignore(pid, tid);
            player.sendMessage(MM.deserialize(cfg.ignoreAdded(),
                    Placeholder.parsed("player", target.getName())));
        }
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> !n.equalsIgnoreCase(sender.getName()))
                    .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}
