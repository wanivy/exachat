package pl.mqsla.mqaio.chat.commands.rp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.chat.MainConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DiceCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.diceConsoleError()));
            return true;
        }

        int maxCount = cfg.diceMaxRolls();
        int count = 1;

        if (args.length > 0) {
            try {
                count = Integer.parseInt(args[0]);
                if (count < 1 || count > maxCount) {
                    sender.sendMessage(MM.deserialize(cfg.diceInfoMax(),
                            Placeholder.unparsed("max", String.valueOf(maxCount))));
                    return true;
                }
            } catch (NumberFormatException e) {
                sender.sendMessage(MM.deserialize(cfg.diceInfo()));
                return true;
            }
        }

        List<String> resultsPool = cfg.diceResults();
        if (resultsPool.isEmpty()) {
            player.sendMessage(Component.text("Ошибка: список результатов в конфиге пуст!"));
            return true;
        }

        List<String> rolled = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            rolled.add(resultsPool.get(ThreadLocalRandom.current().nextInt(resultsPool.size())));
        }

        Component finalMessage = MM.deserialize(cfg.diceFormat(),
                Placeholder.component("player",
                        Component.text(player.getName())
                                .hoverEvent(Component.text("Написать в ЛС"))
                                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "))
                ),
                Placeholder.unparsed("result", String.join(", ", rolled))
        );

        Bukkit.getConsoleSender().sendMessage(finalMessage);

        int radius = cfg.diceRadius();
        for (Player p : player.getWorld().getPlayers()) {
            if (p.getLocation().distance(player.getLocation()) <= radius) {
                p.sendMessage(finalMessage);
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, String @NonNull [] args) {
        if (args.length == 1) {
            int max = MainConfig.getInstance().diceMaxRolls();
            List<String> suggestions = new ArrayList<>();
            for (int i = 1; i <= max; i++) {
                String val = String.valueOf(i);
                if (val.startsWith(args[0])) suggestions.add(val);
            }
            return suggestions;
        }
        return List.of();
    }
}
