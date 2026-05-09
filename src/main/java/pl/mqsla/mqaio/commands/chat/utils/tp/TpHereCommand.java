package pl.mqsla.mqaio.commands.chat.utils.tp;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;

import java.util.List;
import java.util.stream.Collectors;

public class TpHereCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.tphereConsoleError()));
            return true;
        }

        if (!player.hasPermission("mqaio.tphere")) {
            player.sendMessage(MM.deserialize(cfg.tphereNoPermission()));
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(MM.deserialize(cfg.tphereInfo()));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            player.sendMessage(MM.deserialize(cfg.tpherePlayerNotFound(),
                    Placeholder.parsed("player", args[0])));
            return true;
        }

        if (target.equals(player)) {
            player.sendMessage(MM.deserialize(cfg.tphereSelfTeleport()));
            return true;
        }

        target.teleport(player.getLocation());
        player.sendMessage(MM.deserialize(cfg.tphereSuccess(),
                Placeholder.parsed("player", target.getName())));
        target.sendMessage(MM.deserialize(cfg.tphereSuccessTarget(),
                Placeholder.parsed("player", player.getName())));
        TpCommand.sendLog(player, cfg.tpLogHereSuccess(),
                Placeholder.parsed("executor", player.getName()),
                Placeholder.parsed("player", target.getName()));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}