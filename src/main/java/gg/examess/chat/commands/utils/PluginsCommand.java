package gg.examess.chat.commands.utils;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.MainPaper;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import gg.examess.chat.MainConfig;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class PluginsCommand {
    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("plugins")
                .executes(ctx -> run(ctx.getSource()))
                .requires(sender -> sender.getSender().hasPermission("examess.chat.utils.plugins"))
                .build();
    }

    private int run(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.setSpawnConsoleError()));
            return Command.SINGLE_SUCCESS;
        }

        if (player.hasPermission("examess.chat.utils.plugins.bypass")) {
            sendRealPlugins(player);
            return Command.SINGLE_SUCCESS;
        }

        player.sendMessage(MM.deserialize("<#287dab>ℹ<white> Server Plugins (1):\n<#0174b2>Paper Plugins (1):\n <dark_gray>- <green>mqaio-chat\n<#da7605>Bukkit Plugins (0):"));
        return Command.SINGLE_SUCCESS;
    }

    private void sendRealPlugins(Player player) {
        Plugin[] plugins = MainPaper.plugin.getServer().getPluginManager().getPlugins();

        List<Plugin> paperPlugins = new ArrayList<>();
        List<Plugin> bukkitPlugins = new ArrayList<>();

        for (Plugin plugin : plugins) {
            if (!(plugin.getPluginMeta() instanceof org.bukkit.plugin.PluginDescriptionFile)) {
                paperPlugins.add(plugin);
            } else {
                bukkitPlugins.add(plugin);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("<#287dab>ℹ<white> Server Plugins (").append(plugins.length).append("):\n");

        sb.append("<#0174b2>Paper Plugins (").append(paperPlugins.size()).append("):\n");
        if (!paperPlugins.isEmpty()) {
            sb.append(" <dark_gray>- ");
            for (int i = 0; i < paperPlugins.size(); i++) {
                Plugin p = paperPlugins.get(i);
                String color = p.isEnabled() ? "<green>" : "<red>";
                sb.append(color).append(p.getName());
                if (i < paperPlugins.size() - 1) {
                    sb.append("<white>, ");
                }
            }
            sb.append("\n");
        }

        sb.append("<#da7605>Bukkit Plugins (").append(bukkitPlugins.size()).append("):\n");
        if (!bukkitPlugins.isEmpty()) {
            sb.append(" <dark_gray>- ");
            for (int i = 0; i < bukkitPlugins.size(); i++) {
                Plugin p = bukkitPlugins.get(i);
                String color = p.isEnabled() ? "<green>" : "<red>";
                sb.append(color).append(p.getName());
                if (i < bukkitPlugins.size() - 1) {
                    sb.append("<white>, ");
                }
            }
        }

        player.sendMessage(MM.deserialize(sb.toString()));
    }
}
