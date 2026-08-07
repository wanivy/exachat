package gg.examess.chat.listeners;

import gg.examess.chat.managers.*;
import gg.examess.chat.managers.ext.apis.DiscordManager;
import gg.examess.chat.managers.ext.apis.LuckPermsManager;
import gg.examess.chat.managers.ext.apis.NickAPIOptional;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import gg.examess.chat.MainPaper;
import gg.examess.chat.MainConfig;
import me.clip.placeholderapi.PlaceholderAPI;

public class PlayerChatEvent implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final MainPaper plugin;
    public final NickAPIOptional nickAPIOptional;

    public PlayerChatEvent(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();

    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChat(AsyncChatEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();

        if (VanishStaffManager.getInstance().isInStaffChat(player)) {
            event.setCancelled(true);
            String message = PlainTextComponentSerializer.plainText().serialize(event.message());
            String prefix = LuckPermsManager.getInstance().getPlayerPrefix(player);
            String suffix = LuckPermsManager.getInstance().getPlayerSuffix(player);
            if (message.isEmpty()) return;
            sendLocalMessage(player, prefix, suffix, message, null);
            return;
        }

        event.setCancelled(true);

        String message = PlainTextComponentSerializer.plainText().serialize(event.message());
        String prefix = LuckPermsManager.getInstance().getPlayerPrefix(player);
        String suffix = LuckPermsManager.getInstance().getPlayerSuffix(player);

        String cleanMessage = message.startsWith("!") || message.startsWith("~")
                ? message.substring(1).trim()
                : message.trim();

        if (cleanMessage.isEmpty()) {
            player.sendMessage(MM.deserialize(MainConfig.getInstance().chatLengthError()));
            return;
        }

        String originalMessage = null;
        if (MainConfig.getInstance().autoChangeLayoutEnabled()){
            if (ChatPreferencesManager.getInstance().isChangeLayoutEnabled(player.getUniqueId())) {
                if (LayoutTranslator.isWrongLayout(cleanMessage)) {
                    originalMessage = cleanMessage;
                    cleanMessage = LayoutTranslator.translate(cleanMessage);
                }
            }
        }

        if (message.startsWith("~")) {
            if (!MainConfig.getInstance().chatWhisperEnabled()) {
                player.sendMessage(MM.deserialize(MainConfig.getInstance().chatWhisperDisabled()));
                return;
            }
            sendWhisperMessage(player, prefix, suffix, cleanMessage, originalMessage);
            return;
        }

        boolean globalEnabled = MainConfig.getInstance().chatGlobalEnabled();
        boolean localEnabled = MainConfig.getInstance().chatLocalEnabled();

        if (!localEnabled) {
            if (!globalEnabled) {
                player.sendMessage(MM.deserialize(MainConfig.getInstance().chatDisabled()));
                return;
            }
            sendGlobalMessage(player, prefix, suffix, cleanMessage, originalMessage);
            return;
        }

        if (message.startsWith("!") && !globalEnabled) {
            sendLocalMessage(player, prefix, suffix, cleanMessage, originalMessage);
            return;
        }

        if (message.startsWith("!")) {
            sendGlobalMessage(player, prefix, suffix, cleanMessage, originalMessage);
        } else {
            sendLocalMessage(player, prefix, suffix, cleanMessage, originalMessage);
        }
    }

    private void sendGlobalMessage(Player player, String prefix, String suffix, String message, String originalMessage) {
        boolean senderBypass = player.hasPermission("examess.chat.chat.global.bypass");

        Component chatMessageClean = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatGlobal(), originalMessage);
        Component maskedMessage = buildIgnoredComponent(player, chatMessageClean);

        Bukkit.getConsoleSender().sendMessage(chatMessageClean);

        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean isOwnMessage = p.getUniqueId().equals(player.getUniqueId());
            if (!senderBypass && !isOwnMessage && !ChatPreferencesManager.getInstance().isGlobalEnabled(p.getUniqueId())) continue;

            if (IgnoreManager.getInstance().isIgnored(p.getUniqueId(), player.getUniqueId())) {
                p.sendMessage(maskedMessage);
            } else {
                p.sendMessage(chatMessageClean);
            }
        }
        DiscordManager.getInstance().sendGlobalChatMessage(player, message);
    }

    private void sendWhisperMessage(Player player, String prefix, String suffix, String message, String originalMessage) {
        Component chatMessage = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatWhisper(), originalMessage);
        Component maskedMessage = buildIgnoredComponent(player, chatMessage);
        double radius = MainConfig.getInstance().chatWhisperRadius();

        Bukkit.getConsoleSender().sendMessage(chatMessage);
        Bukkit.getScheduler().runTask(plugin, () ->
                player.getWorld().getNearbyPlayers(player.getLocation(), radius).forEach(p -> {
                    if (IgnoreManager.getInstance().isIgnored(p.getUniqueId(), player.getUniqueId())) {
                        p.sendMessage(maskedMessage);
                    } else {
                        p.sendMessage(chatMessage);
                    }
                })
        );
        DiscordManager.getInstance().sendWhisperChatMessage(player, message);
    }

    private void sendLocalMessage(Player player, String prefix, String suffix, String message, String originalMessage) {
        boolean senderBypass = player.hasPermission("examess.chat.chat.local.bypass");
        double radius = MainConfig.getInstance().chatLocalRadius();

        Component chatMessageClean = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatLocal(), originalMessage);
        Component maskedMessage = buildIgnoredComponent(player, chatMessageClean);

        org.bukkit.Location loc = player.getLocation();
        String coords = "[" + loc.getWorld().getName() + " "
                + (int) loc.getX() + "x "
                + (int) loc.getY() + "y "
                + (int) loc.getZ() + "z]";

        Bukkit.getConsoleSender().sendMessage(Component.text(coords + " ").append(chatMessageClean));

        Bukkit.getScheduler().runTask(plugin, () ->
                player.getWorld().getNearbyPlayers(player.getLocation(), radius).forEach(p -> {
                    boolean isOwnMessage = p.getUniqueId().equals(player.getUniqueId());
                    if (!senderBypass && !isOwnMessage && !ChatPreferencesManager.getInstance().isLocalEnabled(p.getUniqueId())) return;

                    if (IgnoreManager.getInstance().isIgnored(p.getUniqueId(), player.getUniqueId())) {
                        p.sendMessage(maskedMessage);
                    } else {
                        p.sendMessage(chatMessageClean);
                    }
                })
        );
        DiscordManager.getInstance().sendLocalChatMessage(player, message);
    }

    private Component buildIgnoredComponent(Player sender, Component originalMessage) {
        String hintFormat = MainConfig.getInstance().ignoredMessageHint();
        String senderName = sender.getName();
        return MM.deserialize(hintFormat, Placeholder.parsed("player", senderName))
                .hoverEvent(HoverEvent.showText(originalMessage));
    }

    private Component buildChatComponent(Player player, String prefix, String suffix, String message, String format, String originalMessage) {
        Component nickComponent = NicknameComponentFactory.build(
                nickAPIOptional, player, "", MainConfig.getInstance().nicknameHoverLines(), plugin.isPlaceholderApiEnabled());

        String parcedFormat = format;
        if (plugin.isPlaceholderApiEnabled()){
            parcedFormat = PlaceholderAPI.setPlaceholders(player, parcedFormat);
        }

        Component messageComponent = MessageParser.parse(player, message, "examess.chat.minimessage");
        if (originalMessage != null && MainConfig.getInstance().changeOriginalHover()) {
            messageComponent = messageComponent.hoverEvent(HoverEvent.showText(Component.text(originalMessage)));
        }

        return MM.deserialize(parcedFormat,
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("prefix", prefix),
                Placeholder.parsed("suffix", suffix),
                Placeholder.component("message", messageComponent)
        );
    }
}
