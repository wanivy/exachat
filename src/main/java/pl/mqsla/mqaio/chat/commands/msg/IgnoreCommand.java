package pl.mqsla.mqaio.chat.commands.msg;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.chat.MainConfig;
import pl.mqsla.mqaio.chat.managers.IgnoreManager;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class IgnoreCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.ignoreConsoleError()));
            return true;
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
            return true;
        }

        String targetName = args[0];

        if (targetName.equalsIgnoreCase(player.getName())) {
            player.sendMessage(MM.deserialize(cfg.ignoreSelf()));
            return true;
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
                return true;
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
            return true;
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

        return true;
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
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