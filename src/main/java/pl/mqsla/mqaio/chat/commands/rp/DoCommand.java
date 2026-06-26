package pl.mqsla.mqaio.chat.commands.rp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.chat.MainConfig;

public class DoCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.doConsoleError()));
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(MM.deserialize(cfg.doInfo()));
            return true;
        }

        String text = String.join(" ", args);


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
        return true;
    }
}
