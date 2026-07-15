package gg.examess.chat.commands.utils;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;

public class SetSpawnCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("setspawn")
                .executes(ctx -> run(ctx.getSource()))
                .requires(sender -> sender.getSender().hasPermission("examess.chat.utils.setspawn"))
                .build();
    }

    private int run(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.setSpawnConsoleError()));
            return Command.SINGLE_SUCCESS;
        }

        if (!player.hasPermission("examess.chat.utils.setspawn")) {
            sender.sendMessage(MM.deserialize(cfg.setSpawnNoPermission()));
            return Command.SINGLE_SUCCESS;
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
        return Command.SINGLE_SUCCESS;
    }
}
