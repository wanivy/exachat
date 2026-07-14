package gg.examess.chat.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import gg.examess.chat.managers.AnnouncementManager;

import java.util.Collection;
import java.util.List;

public class ExaCommand implements BasicCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (args.length == 0) {
            sender.sendMessage(MM.deserialize("<gray>Использование: <white>/exachat reload"));
            return;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("examess.chat.reload")) {
                sender.sendMessage(MM.deserialize(cfg.reloadNoPermission()));
                return;
            }
            cfg.reload();
            AnnouncementManager.getInstance().start(MainPaper.plugin);
            sender.sendMessage(MM.deserialize(cfg.reloadSuccess()));
            return;
        }

        sender.sendMessage(MM.deserialize("<gray>Использование: <white>/exachat reload"));
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        if (args.length == 1) return List.of("reload");
        return List.of();
    }
}
