package gg.examess.chat.commands.rp;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DiceCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public DiceCommand(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    private static final SuggestionProvider<CommandSourceStack> COUNT_SUGGESTIONS = (ctx, builder) -> {
        int max = MainConfig.getInstance().diceMaxRolls();
        String remaining = builder.getRemaining();
        for (int i = 1; i <= max; i++) {
            if (String.valueOf(i).startsWith(remaining)) builder.suggest(i);
        }
        return builder.buildFuture();
    };

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("dice")
                .executes(ctx -> info(ctx.getSource()))
                .then(Commands.argument("count", IntegerArgumentType.integer(1))
                        .suggests(COUNT_SUGGESTIONS)
                        .executes(ctx -> roll(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "count"))))
                .build();
    }

    private int info(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        if (!(sender instanceof Player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
        } else {
            sender.sendMessage(MM.deserialize(cfg.diceInfo()));
        }
        return Command.SINGLE_SUCCESS;
    }

    private int roll(CommandSourceStack source, int count) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
            return Command.SINGLE_SUCCESS;
        }

        int maxCount = cfg.diceMaxRolls();

        if (count < 1 || count > maxCount) {
            sender.sendMessage(MM.deserialize(cfg.diceInfoMax(),
                    Placeholder.unparsed("max", String.valueOf(maxCount))));
            return Command.SINGLE_SUCCESS;
        }

        List<String> resultsPool = cfg.diceResults();
        if (resultsPool.isEmpty()) {
            player.sendMessage(Component.text("Ошибка: список результатов в конфиге пуст!"));
            return Command.SINGLE_SUCCESS;
        }

        List<String> rolled = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            rolled.add(resultsPool.get(ThreadLocalRandom.current().nextInt(resultsPool.size())));
        }

        Component nickComponent = NicknameComponentFactory.build(
                nickAPIOptional, player, MainConfig.getInstance().advancementNickColor());

        Component finalMessage = MM.deserialize(cfg.diceFormat(),
                Placeholder.component("player", nickComponent),
                Placeholder.unparsed("result", String.join(", ", rolled))
        );

        Bukkit.getConsoleSender().sendMessage(finalMessage);

        int radius = cfg.diceRadius();
        for (Player p : player.getWorld().getPlayers()) {
            if (p.getLocation().distance(player.getLocation()) <= radius) {
                p.sendMessage(finalMessage);
            }
        }
        return Command.SINGLE_SUCCESS;
    }
}
