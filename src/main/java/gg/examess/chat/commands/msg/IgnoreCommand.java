package gg.examess.chat.commands.msg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import gg.examess.chat.MainConfig;
import gg.examess.chat.managers.IgnoreManager;

import java.util.*;
import java.util.stream.Collectors;

public class IgnoreCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static final SuggestionProvider<CommandSourceStack> ignore_suggest = (ctx, builder) -> {
        if (!(ctx.getSource().getSender() instanceof Player)) return builder.buildFuture();
        Player self = (Player) ctx.getSource().getSender();
        String remaining = builder.getRemainingLowerCase();
        IgnoreManager ignoreManager = IgnoreManager.getInstance();
        for (Player p: Bukkit.getOnlinePlayers()){
            if (p.getUniqueId().equals(self.getUniqueId())) continue;
            if (!p.getName().toLowerCase().startsWith(remaining)) continue;
            boolean ignore = ignoreManager.isIgnored(self.getUniqueId(), p.getUniqueId());
            builder.suggest(p.getName());
        }
        return builder.buildFuture();
    };

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("ignore")
                .executes(ctx -> runList(ctx.getSource()))
                .then(Commands.argument("target", StringArgumentType.word())
                        .suggests(ignore_suggest)
                        .executes(ctx -> runToggle(ctx.getSource(), StringArgumentType.getString(ctx, "target"))))
                .build();
    }

    private int runList(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.ignoreConsoleError()));
            return Command.SINGLE_SUCCESS;
        }

        Set<UUID> ignored = IgnoreManager.getInstance().getIgnored(player.getUniqueId());
        if (ignored.isEmpty()) {
            player.sendMessage(MM.deserialize(cfg.ignoreListEmpty()));
            return Command.SINGLE_SUCCESS;
        }

        player.sendMessage(MM.deserialize(cfg.ignoreListHeader()));
        for (UUID uid : ignored) {
            Player p = Bukkit.getPlayer(uid);
            String name;
            if (p != null) {
                name = p.getName();
            } else {
                String offlineName = Bukkit.getOfflinePlayer(uid).getName();
                name = offlineName != null ? offlineName : uid.toString();
            }
            player.sendMessage(MM.deserialize(cfg.ignoreListEntry(),
                    Placeholder.parsed("player", name)));
        }
        return Command.SINGLE_SUCCESS;
    }

    private int runToggle(CommandSourceStack source, String targetName) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.ignoreConsoleError()));
            return Command.SINGLE_SUCCESS;
        }

        if (targetName.equalsIgnoreCase(player.getName())) {
            player.sendMessage(MM.deserialize(cfg.ignoreSelf()));
            return Command.SINGLE_SUCCESS;
        }

        IgnoreManager mgr = IgnoreManager.getInstance();
        UUID pid = player.getUniqueId();

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            OfflinePlayer offlineTarget = Arrays.stream(Bukkit.getOfflinePlayers())
                    .filter(op -> targetName.equalsIgnoreCase(op.getName()))
                    .findFirst()
                    .orElse(null);

            if (offlineTarget == null) {
                player.sendMessage(MM.deserialize(cfg.ignoreNotFound(),
                        Placeholder.parsed("player", targetName)));
                return Command.SINGLE_SUCCESS;
            }

            UUID tid = offlineTarget.getUniqueId();
            if (mgr.isIgnored(pid, tid)) {
                mgr.unignore(pid, tid);
                player.sendMessage(MM.deserialize(cfg.ignoreRemoved(),
                        Placeholder.parsed("player", Objects.requireNonNull(offlineTarget.getName()))));
            } else {
                player.sendMessage(MM.deserialize(cfg.ignoreNotFound(),
                        Placeholder.parsed("player", targetName)));
            }
            return Command.SINGLE_SUCCESS;
        }

        UUID tid = target.getUniqueId();
        if (mgr.isIgnored(pid, tid)) {
            mgr.unignore(pid, tid);
            player.sendMessage(MM.deserialize(cfg.ignoreRemoved(),
                    Placeholder.parsed("player", target.getName())));
        } else {
            mgr.ignore(pid, tid);
            player.sendMessage(MM.deserialize(cfg.ignoreAdded(),
                    Placeholder.parsed("player", target.getName())));
        }
        return Command.SINGLE_SUCCESS;
    }
}
