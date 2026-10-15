package gg.examess.chat.commands.utils;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.Permissions;
import gg.examess.chat.Scheduler;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import gg.examess.chat.managers.AnnouncementManager;


public final class ExaCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("exachat")
                .executes(ctx -> info(ctx.getSource()))
                .then(Commands.literal("reload")
                        .requires(sender -> sender.getSender().hasPermission(Permissions.RELOAD))
                        .executes(ctx -> run(ctx.getSource())))
                .build();
    }

    private int info(CommandSourceStack source){
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        sender.sendMessage(MM.deserialize(cfg.reloadInfo()));
        return Command.SINGLE_SUCCESS;
    }

    private int run(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        Scheduler.run(() -> {
            cfg.reload();
            AnnouncementManager.getInstance().start(MainPaper.plugin);
            Runnable notify = () -> sender.sendMessage(MM.deserialize(cfg.reloadSuccess()));
            if (sender instanceof Player player) {
                Scheduler.runEntity(player, notify);
            } else {
                notify.run();
            }
        });
        return Command.SINGLE_SUCCESS;
    }
}
