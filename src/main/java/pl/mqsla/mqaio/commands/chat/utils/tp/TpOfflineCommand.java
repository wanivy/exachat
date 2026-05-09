package pl.mqsla.mqaio.commands.chat.utils.tp;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;
import pl.mqsla.mqaio.managers.TpToggleManager;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TpOfflineCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.tpoConsoleError()));
            return true;
        }

        if (!player.hasPermission("mqaio.tpo")) {
            player.sendMessage(MM.deserialize(cfg.tpoNoPermission()));
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(MM.deserialize(cfg.tpoInfo()));
            return true;
        }

        Player online = Bukkit.getPlayerExact(args[0]);
        if (online != null) {
            player.teleport(online.getLocation());
            player.sendMessage(MM.deserialize(cfg.tpoOnlineSuccess(),
                    Placeholder.parsed("player", online.getName())));
            TpCommand.sendLog(player, cfg.tpLogToPlayer(),
                    Placeholder.parsed("executor", player.getName()),
                    Placeholder.parsed("player", online.getName()));
            return true;
        }

        OfflinePlayer target = findOfflinePlayer(args[0]);
        if (target == null) {
            player.sendMessage(MM.deserialize(cfg.tpoPlayerNotFound(),
                    Placeholder.parsed("player", args[0])));
            return true;
        }

        Location loc = TpToggleManager.getInstance().getLogoutLocation(target.getUniqueId());
        if (loc == null) {
            player.sendMessage(MM.deserialize(cfg.tpoLogoutLocationNotFound(),
                    Placeholder.parsed("player", target.getName() != null ? target.getName() : args[0])));
            return true;
        }

        String name = target.getName() != null ? target.getName() : args[0];
        player.teleport(loc);
        player.sendMessage(MM.deserialize(cfg.tpoSuccess(),
                Placeholder.parsed("player", name)));
        TpCommand.sendLog(player, cfg.tpLogOffline(),
                Placeholder.parsed("executor", player.getName()),
                Placeholder.parsed("player", name));
        return true;
    }

    private OfflinePlayer findOfflinePlayer(String name) {
        for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
            if (op.getName() != null && op.getName().equalsIgnoreCase(name)) return op;
        }
        return null;
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            return Arrays.stream(Bukkit.getOfflinePlayers())
                    .filter(p -> p.getName() != null && p.getName().toLowerCase().startsWith(input))
                    .map(OfflinePlayer::getName)
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}