package gg.examess.chat.commands.rp;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.MainPaper;
import gg.examess.chat.managers.NickAPIOptional;
import gg.examess.chat.managers.NicknameComponentFactory;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import gg.examess.chat.MainConfig;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TryCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public TryCommand(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("try")
                .executes(ctx -> info(ctx.getSource()))
                .then(Commands.argument("action", StringArgumentType.greedyString())
                        .executes(ctx -> run(ctx.getSource(), StringArgumentType.getString(ctx, "action"))))
                .build();
    }

    private int info(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        if (!(sender instanceof Player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
        } else {
            sender.sendMessage(MM.deserialize(cfg.tryInfo()));
        }
        return Command.SINGLE_SUCCESS;
    }

    private int run(CommandSourceStack source, String action) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
            return Command.SINGLE_SUCCESS;
        }

        List<String> results = cfg.tryResults();
        String result = results.get(ThreadLocalRandom.current().nextInt(results.size()));

        Component nickComponent = NicknameComponentFactory.build(
                nickAPIOptional, player, MainConfig.getInstance().advancementNickColor());

        Component finalMessage = MM.deserialize(cfg.tryFormat(),
                Placeholder.component("player", nickComponent),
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
