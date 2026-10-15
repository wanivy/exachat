package gg.examess.chat.commands.msg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import gg.examess.chat.Permissions;
import gg.examess.chat.Scheduler;
import gg.examess.chat.managers.VanishStaffManager;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class MsgCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;

    public MsgCommand(MainPaper plugin) {
        this.plugin = plugin;
    }

    public static final Map<UUID, UUID> lastTarget = new ConcurrentHashMap<>();

    private static final SuggestionProvider<CommandSourceStack> TARGET_SUGGESTIONS =
            (ctx, builder) -> suggestTargets(ctx.getSource().getSender(), builder);

    private static CompletableFuture<Suggestions> suggestTargets(CommandSender sender, SuggestionsBuilder builder) {
        CompletableFuture<Suggestions> result = new CompletableFuture<>();
        Runnable collect = () -> {
            boolean canSeeVanished = sender.hasPermission(Permissions.VANISH_SEE);
            UUID activeDialog = sender instanceof Player player ? lastTarget.get(player.getUniqueId()) : null;
            String remaining = builder.getRemainingLowerCase();
            List<CompletableFuture<String>> candidates = new ArrayList<>();

            for (Player target : Bukkit.getOnlinePlayers()) {
                String name = target.getName();
                if (!name.toLowerCase(Locale.ROOT).startsWith(remaining)) continue;
                CompletableFuture<String> candidate = new CompletableFuture<>();
                candidates.add(candidate);
                Scheduler.runEntity(target, () -> {
                    try {
                        boolean visible = canSeeVanished || target.getUniqueId().equals(activeDialog)
                                || !VanishStaffManager.getInstance().isVanished(target);
                        candidate.complete(visible ? name : null);
                    } catch (RuntimeException exception) {
                        candidate.completeExceptionally(exception);
                    }
                }, () -> candidate.complete(null));
            }

            CompletableFuture.allOf(candidates.toArray(CompletableFuture[]::new))
                    .whenComplete((unused, failure) -> {
                        if (failure != null) {
                            result.completeExceptionally(failure);
                            return;
                        }
                        for (CompletableFuture<String> candidate : candidates) {
                            String name = candidate.join();
                            if (name != null) builder.suggest(name);
                        }
                        result.complete(builder.build());
                    });
        };
        if (sender instanceof Player player) {
            Scheduler.runEntity(player, collect, () -> result.complete(builder.build()));
        } else {
            collect.run();
        }
        return result;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("msg")
                .executes(ctx -> info(ctx.getSource()))
                .then(Commands.argument("target", StringArgumentType.word())
                        .suggests(TARGET_SUGGESTIONS)
                        .executes(ctx -> info(ctx.getSource()))
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(ctx -> send(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "target"),
                                        StringArgumentType.getString(ctx, "message")))))
                .build();
    }

    private int info(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        sender.sendMessage(MM.deserialize(sender instanceof Player ? cfg.msgInfo() : cfg.consoleError()));
        return Command.SINGLE_SUCCESS;
    }

    private int send(CommandSourceStack source, String targetName, String message) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
            return Command.SINGLE_SUCCESS;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                    Placeholder.unparsed("player", targetName)));
            return Command.SINGLE_SUCCESS;
        }

        PrivateMessages.send(plugin, player, target, message, true);
        return Command.SINGLE_SUCCESS;
    }
}
