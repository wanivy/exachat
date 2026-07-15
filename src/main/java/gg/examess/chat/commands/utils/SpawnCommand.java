package gg.examess.chat.commands.utils;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class SpawnCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("spawn")
                .executes(ctx -> self(ctx.getSource()))
                .requires(sender -> sender.getSender().hasPermission("examess.chat.utils.spawn"))
                .then(Commands.argument("target", ArgumentTypes.player())
                        .requires(src -> src.getSender().hasPermission("examess.chat.utils.spawn.other"))
                        .executes(ctx -> other(ctx)))
                .build();
    }

    private int self(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.spawnConsoleError()));
            return Command.SINGLE_SUCCESS;
        }

        if (!player.hasPermission("examess.chat.utils.spawn")) {
            player.sendMessage(MM.deserialize(cfg.spawnNoPermission()));
            return Command.SINGLE_SUCCESS;
        }

        if (!teleportToSpawn(player, cfg)) return Command.SINGLE_SUCCESS;
        player.sendMessage(MM.deserialize(cfg.spawnSuccess()));
        return Command.SINGLE_SUCCESS;
    }

    private int other(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        MainConfig cfg = MainConfig.getInstance();

        List<Player> resolved = ctx.getArgument("target", PlayerSelectorArgumentResolver.class)
                .resolve(source);

        if (resolved.isEmpty()) return Command.SINGLE_SUCCESS;
        Player target = resolved.get(0);

        teleportToSpawn(target, cfg);
        target.sendMessage(MM.deserialize(cfg.spawnSuccess()));

        if (!source.getSender().equals(target)) {
            source.getSender().sendMessage(MM.deserialize(
                    "<#339DD7> ℹ <#FFFDD0>Игрок <gold>" + target.getName()
                            + "<#FFFDD0> отправлен на спавн."));
        }
        return Command.SINGLE_SUCCESS;
    }

    public static boolean teleportToSpawn(Player player, MainConfig cfg) {
        String raw = cfg.getSpawnLocationRaw();
        if (raw == null || raw.isBlank()) {
            player.sendMessage(MM.deserialize(cfg.spawnLocationNotSet()));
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
                player.sendMessage(MM.deserialize(cfg.spawnLocationNotSet()));
                return false;
            }

            int highestY = world.getHighestBlockYAt((int) x, (int) z);
            double finalY = Math.max(y, highestY + 1);

            Location spawnLoc = new Location(world, x, finalY, z, yaw, pitch);
            player.teleport(spawnLoc);
            return true;
        } catch (Exception e) {
            player.sendMessage(MM.deserialize(cfg.spawnLocationReadError()));
            return false;
        }
    }

}