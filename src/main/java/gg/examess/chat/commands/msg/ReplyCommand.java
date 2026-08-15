package gg.examess.chat.commands.msg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.MainPaper;
import gg.examess.chat.Permissions;
import gg.examess.chat.managers.MessageParser;
import gg.examess.chat.managers.ext.apis.NickAPIOptional;
import gg.examess.chat.managers.NicknameComponentFactory;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import gg.examess.chat.MainConfig;
import gg.examess.chat.managers.VanishStaffManager;

import java.util.UUID;

public class ReplyCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public ReplyCommand(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("reply")
                .executes(ctx -> info(ctx.getSource()))
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(ctx -> reply(ctx.getSource(), StringArgumentType.getString(ctx, "message"))))
                .build();
    }

    private int info(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();
        if (!(sender instanceof Player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
        } else {
            sender.sendMessage(MM.deserialize(cfg.replyInfo()));
        }
        return Command.SINGLE_SUCCESS;
    }

    private int reply(CommandSourceStack source, String message) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
            return Command.SINGLE_SUCCESS;
        }

        UUID targetUUID = MsgCommand.lastTarget.get(player.getUniqueId());
        if (targetUUID == null) {
            player.sendMessage(MM.deserialize(cfg.replyNoTarget()));
            return Command.SINGLE_SUCCESS;
        }

        Player target = Bukkit.getPlayer(targetUUID);
        if (target == null || !target.isOnline()) {
            String name = Bukkit.getOfflinePlayer(targetUUID).getName();
            player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                    Placeholder.parsed("player", name != null ? name : targetUUID.toString())));
            return Command.SINGLE_SUCCESS;
        }

        boolean vanished = VanishStaffManager.getInstance().isVanished(target);
        if (vanished) {
            boolean canSeeVanished = player.hasPermission("examess.chat.vanish.see");
            boolean hasActiveDialog = target.getUniqueId().equals(MsgCommand.lastTarget.get(player.getUniqueId()));
            if (!canSeeVanished && !hasActiveDialog) {
                player.sendMessage(MM.deserialize(cfg.msgTargetOffline(),
                        Placeholder.parsed("player", target.getName())));
                return Command.SINGLE_SUCCESS;
            }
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
        player.sendMessage(toPlayer);
        Bukkit.getConsoleSender().sendMessage(toPlayer);

        MsgCommand.lastTarget.put(player.getUniqueId(), target.getUniqueId());
        MsgCommand.lastTarget.put(target.getUniqueId(), player.getUniqueId());
        return Command.SINGLE_SUCCESS;
    }
}