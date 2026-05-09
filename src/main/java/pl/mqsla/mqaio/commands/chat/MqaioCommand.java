package pl.mqsla.mqaio.commands.chat;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;
import pl.mqsla.mqaio.MainPaper;
import pl.mqsla.mqaio.managers.AnnouncementManager;
import pl.mqsla.mqaio.managers.FilterManager;

import java.util.List;

public class MqaioCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (args.length == 0) {
            sender.sendMessage(MM.deserialize("<gray>Использование: <white>/mqaio reload"));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("mqaio.reload")) {
                sender.sendMessage(MM.deserialize(cfg.reloadNoPermission()));
                return true;
            }
            cfg.reload();
            FilterManager.getInstance().reloadRegex();
            AnnouncementManager.getInstance().start(MainPaper.plugin);
            sender.sendMessage(MM.deserialize(cfg.reloadSuccess()));
            return true;
        }

        sender.sendMessage(MM.deserialize("<gray>Использование: <white>/mqaio reload"));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (args.length == 1) return List.of("reload");
        return List.of();
    }
}