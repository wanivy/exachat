package gg.examess.chat.commands.utils;

import com.google.common.collect.Lists;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.MainConfig;
import gg.examess.chat.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class PluginsCommand {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static final TextColor INFO_COLOR = TextColor.color(52, 159, 218);

    private static final Component SERVER_PLUGIN_INFO = Component.text("ℹ What is a server plugin?", INFO_COLOR)
            .append(asPlainComponents("""
                                      Server plugins can add new behavior to your server!
                                      You can find new plugins on Paper's plugin repository, Hangar.
                                      
                                      https://hangar.papermc.io/
                                      """));

    private static final Component INFO_ICON_START = Component.text("ℹ ", INFO_COLOR);
    private static final Component PLUGIN_TICK = Component.text("- ", NamedTextColor.DARK_GRAY);
    private static final Component PLUGIN_TICK_EMPTY = Component.text(" ");

    private static final Component INFO_ICON_SERVER_PLUGIN = INFO_ICON_START.hoverEvent(SERVER_PLUGIN_INFO).clickEvent(ClickEvent.openUrl("https://docs.papermc.io/paper/adding-plugins"));

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("plugins")
                .executes(ctx -> run(ctx.getSource()))
                .requires(sender -> sender.getSender().hasPermission(Permissions.UTILS_PLUGINS))
                .build();
    }

    public LiteralCommandNode<CommandSourceStack> buildalias() {
        return Commands.literal("pl")
                .executes(ctx -> run(ctx.getSource()))
                .requires(sender -> sender.getSender().hasPermission(Permissions.UTILS_PLUGINS))
                .build();
    }

    private int run(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.consoleError()));
            return Command.SINGLE_SUCCESS;
        }

        if (player.hasPermission(Permissions.UTILS_PLUGINS_BYPASS)) {
            sendRealPlugins(player);
        } else {
            sendFakePlugins(player);
        }
        return Command.SINGLE_SUCCESS;
    }

    private void sendFakePlugins(Player player) {
        Plugin self = JavaPlugin.getProvidingPlugin(PluginsCommand.class);

        TreeMap<String, Plugin> paperPlugins = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        paperPlugins.put(self.getPluginMeta().getDisplayName(), self);

        TreeMap<String, Plugin> bukkitPlugins = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        sendPluginsMessage(player, paperPlugins, bukkitPlugins);
    }

    private void sendRealPlugins(Player player) {
        TreeMap<String, Plugin> paperPlugins = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        TreeMap<String, Plugin> bukkitPlugins = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            String name = plugin.getPluginMeta().getDisplayName();
            if (plugin.getPluginMeta() instanceof PluginDescriptionFile) {
                bukkitPlugins.put(name, plugin);
            } else {
                paperPlugins.put(name, plugin);
            }
        }

        sendPluginsMessage(player, paperPlugins, bukkitPlugins);
    }

    private void sendPluginsMessage(Player player, TreeMap<String, Plugin> paperPlugins, TreeMap<String, Plugin> bukkitPlugins) {
        int paperCount = paperPlugins.size();
        int bukkitCount = bukkitPlugins.size();
        int total = paperCount + bukkitCount;
        boolean showCounts = paperCount > 0 && bukkitCount > 0;

        player.sendMessage(Component.text()
                .append(INFO_ICON_SERVER_PLUGIN)
                .append(Component.text("Server Plugins (" + total + "):", NamedTextColor.WHITE))
                .build());

        if (!paperPlugins.isEmpty()) {
            player.sendMessage(header("Paper Plugins", TextColor.color(0x0288D1), paperCount, showCounts));
            formatPlugins(paperPlugins).forEach(player::sendMessage);
        }

        if (!bukkitPlugins.isEmpty()) {
            player.sendMessage(header("Bukkit Plugins", TextColor.color(0xED8106), bukkitCount, showCounts));
            formatPlugins(bukkitPlugins).forEach(player::sendMessage);
        }
    }

    private static Component header(String title, TextColor color, int count, boolean showCount) {
        var builder = Component.text().color(color).append(Component.text(title));
        if (showCount) {
            builder.appendSpace().append(Component.text("(" + count + ")"));
        }
        return builder.append(Component.text(":")).build();
    }

    private static Component asPlainComponents(String strings) {
        TextComponent.Builder builder = Component.text();
        for (String string : strings.split("\n")) {
            builder.append(Component.newline());
            builder.append(Component.text(string, NamedTextColor.WHITE));
        }
        return builder.build();
    }

    private static List<Component> formatPlugins(TreeMap<String, Plugin> plugins) {
        List<Component> entries = new ArrayList<>(plugins.size());
        for (Plugin plugin : plugins.values()) {
            entries.add(formatPlugin(plugin));
        }

        List<Component> lines = new ArrayList<>();
        boolean first = true;
        for (List<Component> chunk : Lists.partition(entries, 10)) {
            Component prefix = first ? PLUGIN_TICK : PLUGIN_TICK_EMPTY;
            first = false;
            lines.add(Component.space().append(prefix)
                    .append(Component.join(JoinConfiguration.commas(true), chunk)));
        }
        return lines;
    }

    private static Component formatPlugin(Plugin plugin) {
        TextComponent.Builder builder = Component.text();

        String name = plugin.getPluginMeta().getName();
        TextColor color = plugin.isEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED;
        builder.append(Component.text(name, color)
                        .hoverEvent(pluginInfoHover(plugin))
                        .clickEvent(ClickEvent.runCommand("/version " + name)));

        return builder.build();
    }

    private static Component pluginInfoHover(Plugin plugin) {
        PluginMeta meta = plugin.getPluginMeta();
        TextComponent.Builder builder = Component.text();

        builder.append(Component.text("Version: ", NamedTextColor.WHITE))
                .append(Component.text(meta.getVersion(), NamedTextColor.GREEN));

        String description = meta.getDescription();
        if (description != null && !description.isBlank()) {
            builder.append(Component.newline())
                    .append(Component.text("Description: ", NamedTextColor.WHITE))
                    .append(Component.text(description, NamedTextColor.GREEN));
        }

        String website = meta.getWebsite();
        if (website != null && !website.isBlank()) {
            builder.append(Component.newline())
                    .append(Component.text("Website: ", NamedTextColor.WHITE))
                    .append(Component.text(website, NamedTextColor.GREEN));
        }

        List<String> authors = meta.getAuthors();
        if (!authors.isEmpty()) {
            builder.append(Component.newline())
                    .append(Component.text("Author: ", NamedTextColor.WHITE))
                    .append(Component.text(String.join(", ", authors), NamedTextColor.GREEN));
        }

        return builder.build();
    }
}