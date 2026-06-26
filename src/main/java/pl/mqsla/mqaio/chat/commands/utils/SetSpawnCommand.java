package pl.mqsla.mqaio.chat.commands.utils;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.chat.MainConfig;

public class SetSpawnCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.setSpawnConsoleError()));
            return true;
        }

        if (!player.hasPermission("mqaio.utils.setspawn")) {
            sender.sendMessage(MM.deserialize(cfg.setSpawnNoPermission()));
            return true;
        }

        if (args.length > 0) {
            player.sendMessage(MM.deserialize(cfg.setSpawnInfo()));
            return true;
        }

        Location loc = player.getLocation();
        double x = Math.floor(loc.getX()) + 0.5;
        double y = loc.getY();
        double z = Math.floor(loc.getZ()) + 0.5;
        float yaw = loc.getYaw();
        float pitch = loc.getPitch();
        String worldName = loc.getWorld().getName();

        cfg.setSpawnLocationRaw(worldName, x, y, z, yaw, pitch);
        player.getWorld().setSpawnLocation(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());

        player.sendMessage(MM.deserialize(cfg.setSpawnSuccess()));
        return true;
    }
}