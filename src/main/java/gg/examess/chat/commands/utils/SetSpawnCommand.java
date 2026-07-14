package gg.examess.chat.commands.utils;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;

public class SetSpawnCommand implements BasicCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.setSpawnConsoleError()));
            return;
        }

        if (!player.hasPermission("examess.chat.utils.setspawn")) {
            sender.sendMessage(MM.deserialize(cfg.setSpawnNoPermission()));
            return;
        }

        if (args.length > 0) {
            player.sendMessage(MM.deserialize(cfg.setSpawnInfo()));
            return;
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
    }
}
