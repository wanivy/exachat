package gg.examess.chat.commands.msg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ReplyCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;

    public ReplyCommand(MainPaper plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("reply")
                .executes(ctx -> info(ctx.getSource()))
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(ctx -> reply(ctx.getSource(), StringArgumentType.getString(ctx, "message"))))
                .build();
    }

    private int info(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        sender.sendMessage(MM.deserialize(sender instanceof Player ? cfg.replyInfo() : cfg.consoleError()));
        return Command.SINGLE_SUCCESS;
    }

    private int reply(CommandSourceStack source, String message) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
            return Command.SINGLE_SUCCESS;
        }

        PrivateMessages.reply(plugin, player, message);
        return Command.SINGLE_SUCCESS;
    }
}
