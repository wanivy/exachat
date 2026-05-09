package pl.mqsla.mqaio.commands.chat.utils;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class WorldTPCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.worldTpConsoleError()));
            return true;
        }

        if (!player.hasPermission("mqaio.worldtp")) {
            player.sendMessage(MM.deserialize(cfg.worldTpNoPermission()));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(MM.deserialize(cfg.worldTpInfo()));
            return true;
        }

        World targetWorld = player.getServer().getWorld(args[0]);
        if (targetWorld != null) {
            player.teleport(targetWorld.getSpawnLocation());
            player.sendMessage(MM.deserialize(cfg.worldTpSuccess(),
                    Placeholder.parsed("world", args[0])));
        } else {
            player.sendMessage(MM.deserialize(cfg.worldTpNotFound(),
                    Placeholder.parsed("world", args[0])));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, @NonNull String[] args) {
        if (args.length == 1) {
            return sender.getServer().getWorlds().stream()
                    .map(World::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
