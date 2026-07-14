package gg.examess.chat.commands.rp;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TryCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("try")
                .executes(ctx -> {
                    CommandSender sender = ctx.getSource().getSender();
                    MainConfig cfg = MainConfig.getInstance();
                    if (!(sender instanceof Player)) {
                        sender.sendMessage(MM.deserialize(cfg.tryConsoleError()));
                    } else {
                        sender.sendMessage(MM.deserialize(cfg.tryInfo()));
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.argument("action", StringArgumentType.greedyString())
                        .executes(ctx -> run(ctx.getSource(), StringArgumentType.getString(ctx, "action"))))
                .build();
    }

    private int run(CommandSourceStack source, String action) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.tryConsoleError()));
            return Command.SINGLE_SUCCESS;
        }

        List<String> results = cfg.tryResults();
        String result = results.get(ThreadLocalRandom.current().nextInt(results.size()));

        Component finalMessage = MM.deserialize(cfg.tryFormat(),
                Placeholder.component("player",
                        Component.text(player.getName())
                                .hoverEvent(Component.text("Написать в ЛС"))
                                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "))
                ),
                Placeholder.unparsed("action", action),
                Placeholder.parsed("r", result)
        );

        Bukkit.getConsoleSender().sendMessage(finalMessage);

        int radius = cfg.tryRadius();
        for (Player p : player.getWorld().getPlayers()) {
            if (p.getLocation().distance(player.getLocation()) <= radius) {
                p.sendMessage(finalMessage);
            }
        }
        return Command.SINGLE_SUCCESS;
    }
}
