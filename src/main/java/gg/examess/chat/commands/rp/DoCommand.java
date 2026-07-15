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

public class DoCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("do")
                .executes(ctx -> {
                    CommandSender sender = ctx.getSource().getSender();
                    MainConfig cfg = MainConfig.getInstance();
                    if (!(sender instanceof Player)) {
                        sender.sendMessage(MM.deserialize(cfg.doConsoleError()));
                    } else {
                        sender.sendMessage(MM.deserialize(cfg.doInfo()));
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.argument("action", StringArgumentType.greedyString())
                        .executes(ctx -> run(ctx.getSource(), StringArgumentType.getString(ctx, "action"))))
                .build();
    }

    private int run(CommandSourceStack source, String text) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.doConsoleError()));
            return Command.SINGLE_SUCCESS;
        }

        Component doMessage = MM.deserialize(cfg.doFormat(),
                Placeholder.component("player",
                        Component.text(player.getName())
                                .hoverEvent(Component.text("Написать в ЛС"))
                                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "))
                ),
                Placeholder.unparsed("action", text)
        );

        Bukkit.getConsoleSender().sendMessage(doMessage);

        int radius = cfg.doRadius();
        for (Player p : player.getWorld().getPlayers()) {
            if (p.getLocation().distance(player.getLocation()) <= radius) {
                p.sendMessage(doMessage);
            }
        }
        return Command.SINGLE_SUCCESS;
    }
}
