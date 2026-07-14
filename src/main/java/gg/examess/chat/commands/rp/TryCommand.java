package gg.examess.chat.commands.rp;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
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

public class TryCommand implements BasicCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.tryConsoleError()));
            return;
        }

        if (args.length < 1) {
            sender.sendMessage(MM.deserialize(cfg.tryInfo()));
            return;
        }

        String action = String.join(" ", args);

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
    }
}
