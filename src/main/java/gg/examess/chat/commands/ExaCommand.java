package gg.examess.chat.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import gg.examess.chat.managers.AnnouncementManager;


public final class ExaCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("exachat")
                .executes(ctx -> {
                    ctx.getSource().getSender().sendMessage(
                            MM.deserialize("<gray>Этот сервер использует самописную версию чата созданный ex-amess"));
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("reload")
                        .requires(sender -> sender.getSender().hasPermission("examess.chat.reload"))
                        .executes(ctx -> {
                            CommandSender sender = ctx.getSource().getSender();
                            MainConfig cfg = MainConfig.getInstance();
                            if (!sender.hasPermission("examess.chat.reload")) {
                                sender.sendMessage(MM.deserialize(cfg.reloadNoPermission()));
                                return Command.SINGLE_SUCCESS;
                            }
                            cfg.reload();
                            AnnouncementManager.getInstance().start(MainPaper.plugin);
                            sender.sendMessage(MM.deserialize(cfg.reloadSuccess()));
                            return Command.SINGLE_SUCCESS;
                        }))
                .build();
    }
}
