package pl.mqsla.mqaio.chat.commands.utils;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.chat.MainConfig;

import java.util.List;
import java.util.stream.Collectors;

public class SpawnCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (args.length == 1) {
            if (!(sender instanceof Player) && !sender.hasPermission("mqaio.utils.spawn.other")) {
                sender.sendMessage(MM.deserialize("<red> ⚠ <#FFFDD0>У вас нет прав для отправки игроков на спавн."));
                return true;
            }
            if (sender instanceof Player sp && !sp.hasPermission("mqaio.utils.spawn.other")) {
                sp.sendMessage(MM.deserialize("<red> ⚠ <#FFFDD0>У вас нет прав для отправки игроков на спавн."));
                return true;
            }

            Player target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(MM.deserialize("<red> ⚠ <#FFFDD0>Игрок <gold>" + args[0] + "<#FFFDD0> не найден."));
                return true;
            }

            teleportToSpawn(target, cfg);
            target.sendMessage(MM.deserialize(cfg.spawnSuccess()));
            if (!sender.equals(target)) {
                sender.sendMessage(MM.deserialize("<#339DD7> ℹ <#FFFDD0>Игрок <gold>" + target.getName() + "<#FFFDD0> отправлен на спавн."));
            }
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.spawnConsoleError()));
            return true;
        }

        if (!player.hasPermission("mqaio.utils.spawn")) {
            player.sendMessage(MM.deserialize(cfg.spawnNoPermission()));
            return true;
        }

        if (args.length > 1) {
            player.sendMessage(MM.deserialize(cfg.spawnInfo()));
            return true;
        }

        if (!teleportToSpawn(player, cfg)) return true;
        player.sendMessage(MM.deserialize(cfg.spawnSuccess()));
        return true;
    }

    public static boolean teleportToSpawn(Player player, MainConfig cfg) {
        String raw = cfg.getSpawnLocationRaw();
        if (raw == null || raw.isBlank()) {
            player.sendMessage(MM.deserialize("<red> ⚠ <#FFFDD0>Точка спавна не установлена. Используйте /setspawn."));
            return false;
        }

        try {
            int colonIdx = raw.indexOf(':');
            String worldName = raw.substring(0, colonIdx);
            String[] coords = raw.substring(colonIdx + 1).split(",");
            double x = Double.parseDouble(coords[0].trim());
            double y = Double.parseDouble(coords[1].trim());
            double z = Double.parseDouble(coords[2].trim());
            float yaw = coords.length > 3 ? Float.parseFloat(coords[3].trim()) : 0f;
            float pitch = coords.length > 4 ? Float.parseFloat(coords[4].trim()) : 0f;

            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                player.sendMessage(MM.deserialize("<red> ⚠ <#FFFDD0>Мир спавна не найден."));
                return false;
            }

            int highestY = world.getHighestBlockYAt((int) x, (int) z);
            double finalY = Math.max(y, highestY + 1);

            Location spawnLoc = new Location(world, x, finalY, z, yaw, pitch);
            player.teleport(spawnLoc);
            return true;
        } catch (Exception e) {
            player.sendMessage(MM.deserialize("<red> ⚠ <#FFFDD0>Ошибка при чтении точки спавна из конфига."));
            return false;
        }
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
        if (args.length == 1 && sender.hasPermission("mqaio.utils.spawn.other")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}