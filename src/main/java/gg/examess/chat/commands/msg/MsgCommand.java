package gg.examess.chat.commands.msg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.MainPaper;
import gg.examess.chat.Permissions;
import gg.examess.chat.managers.*;
import gg.examess.chat.managers.ext.apis.NickAPIOptional;
import gg.examess.chat.managers.VanishStaffManager;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import gg.examess.chat.MainConfig;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MsgCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public MsgCommand(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    public static final Map<UUID, UUID> lastTarget = new ConcurrentHashMap<>();

    private static final SuggestionProvider<CommandSourceStack> TARGET_SUGGESTIONS = (ctx, builder) -> {
        CommandSender sender = ctx.getSource().getSender();
        String remaining = builder.getRemainingLowerCase();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.getName().toLowerCase().startsWith(remaining)) continue;
            if (VanishStaffManager.getInstance().isVanished(p)) {
                boolean canSee = sender.hasPermission(Permissions.VANISH_SEE);
                boolean activeDialog = sender instanceof Player sp
                        && p.getUniqueId().equals(lastTarget.get(sp.getUniqueId()));
                if (!canSee && !activeDialog) continue;
            }
            builder.suggest(p.getName());
        }
        return builder.buildFuture();
    };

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
        if (!(sender instanceof Player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
        } else {
            sender.sendMessage(MM.deserialize(cfg.msgInfo()));
        }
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
        if (target == null || !target.isOnline()) {
            player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                    Placeholder.parsed("player", targetName)));
            return Command.SINGLE_SUCCESS;
        }

        boolean vanished = VanishStaffManager.getInstance().isVanished(target);
        if (vanished) {
            boolean canSeeVanished = player.hasPermission(Permissions.VANISH_SEE);
            boolean hasActiveDialog = target.getUniqueId().equals(lastTarget.get(player.getUniqueId()));
            if (!canSeeVanished && !hasActiveDialog) {
                player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                        Placeholder.parsed("player", targetName)));
                return Command.SINGLE_SUCCESS;
            }
        }

        if (target.getUniqueId() == player.getUniqueId()) {
            player.sendMessage(MM.deserialize(cfg.msgTargetIsYou(),
                    Placeholder.parsed("player", target.getName())));
            return Command.SINGLE_SUCCESS;
        }

        if (IgnoreManager.getInstance().isIgnored(target.getUniqueId(), player.getUniqueId())) {
            player.sendMessage(MM.deserialize(cfg.ignoreBlockedSender(),
                    Placeholder.parsed("player", target.getName())));
            return Command.SINGLE_SUCCESS;
        }

        if (IgnoreManager.getInstance().isIgnored(player.getUniqueId(), target.getUniqueId())) {
            player.sendMessage(MM.deserialize(cfg.ignoreBlockedTarget(),
                    Placeholder.parsed("player", target.getName())));
            return Command.SINGLE_SUCCESS;
        }

        Component nickComponent = NicknameComponentFactory.build(
                nickAPIOptional, player, "", cfg.nicknameHoverLines(), plugin.isPlaceholderApiEnabled());

        Component parsedMessage = MessageParser.parse(player, message, Permissions.UTILS_MINIMESSAGE,
                nickAPIOptional, plugin.isPlaceholderApiEnabled());

        Component toTarget = MM.deserialize(cfg.msgFormatTarget() + " ",
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("target", target.getName()),
                Placeholder.component("message", parsedMessage));

        Component toPlayer = MM.deserialize(cfg.msgFormatPlayer() + " ",
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("target", target.getName()),
                Placeholder.component("message", parsedMessage));

        target.sendMessage(toTarget);
        playSound(target, cfg.msgSoundReceiveEnabled(), cfg.msgSoundReceive(), cfg.msgSoundVolume(), cfg.msgSoundPitch());

        player.sendMessage(toPlayer);
        playSound(player, cfg.msgSoundSentEnabled(), cfg.msgSoundSent(), cfg.msgSoundVolume(), cfg.msgSoundPitch());

        Bukkit.getConsoleSender().sendMessage(toPlayer);

        lastTarget.put(player.getUniqueId(), target.getUniqueId());
        lastTarget.put(target.getUniqueId(), player.getUniqueId());

        return Command.SINGLE_SUCCESS;
    }

    private void playSound(Player player, boolean enabled, String sound, float volume, float pitch) {
        if (!enabled || sound == null) return;
        player.playSound(player.getLocation(), sound, volume, pitch);
    }
}