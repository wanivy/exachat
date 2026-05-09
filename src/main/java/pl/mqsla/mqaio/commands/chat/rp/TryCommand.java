package pl.mqsla.mqaio.commands.chat.rp;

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
import pl.mqsla.mqaio.MainConfig;
import pl.mqsla.mqaio.managers.FilterManager;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TryCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.tryConsoleError()));
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(MM.deserialize(cfg.tryInfo()));
            return true;
        }

        String action = String.join(" ", args);

        FilterManager filter = FilterManager.getInstance();
        if (filter.isEnabled() && filter.isChatTarget() && !player.hasPermission("mqaio.filter.bypass")) {
            String found = filter.findForbiddenSymbol(action);
            if (found != null) {
                String msg = cfg.filterMessage().replace("<symbol>", found);
                player.sendMessage(MM.deserialize(msg));
                return true;
            }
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
        return true;
    }
}
