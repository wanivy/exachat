package gg.examess.chat.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.metadata.MetadataValue;
import gg.examess.chat.MainPaper;
import gg.examess.chat.MainConfig;
import gg.examess.chat.managers.ChatPreferencesManager;
import gg.examess.chat.managers.DiscordManager;
import gg.examess.chat.managers.IgnoreManager;
import gg.examess.chat.managers.LuckPermsManager;
import me.clip.placeholderapi.PlaceholderAPI;

public class PlayerChatEvent implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public PlayerChatEvent(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = new NickAPIOptional();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChat(AsyncChatEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();

        if (isInStaffChat(player)) {
            event.setCancelled(true);
            String message = PlainTextComponentSerializer.plainText().serialize(event.message());
            String prefix = LuckPermsManager.getInstance().getPlayerPrefix(player);
            String suffix = LuckPermsManager.getInstance().getPlayerSuffix(player);
            if (message.isEmpty()) return;
            sendLocalMessage(player, prefix, suffix, message);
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
            player.sendMessage(MM.deserialize("<red>⚠ <#FFFDD0>Ошибка: Сообщение слишком короткое!"));
            return;
        }

        if (message.startsWith("!")) {
            if (!MainConfig.getInstance().chatGlobalEnabled()) {
                player.sendMessage(MM.deserialize("<red>⚠ <#FFFDD0>Глобальный чат отключен!"));
                return;
            }
            sendGlobalMessage(player, prefix, suffix, cleanMessage);
        } else if (message.startsWith("~")) {
            if (!MainConfig.getInstance().chatWhisperEnabled()) {
                player.sendMessage(MM.deserialize("<red>⚠ <#FFFDD0>Чат шепотом отключен!"));
                return;
            }
            sendWhisperMessage(player, prefix, suffix, cleanMessage);
        } else {
            if (!MainConfig.getInstance().chatLocalEnabled()) {
                player.sendMessage(MM.deserialize("<red>⚠ <#FFFDD0>Локальный чат отключен!"));
                return;
            }
            sendLocalMessage(player, prefix, suffix, cleanMessage);
        }
    }

    private boolean isInStaffChat(Player player) {
        if (player.hasMetadata("staffchat")) {
            for (MetadataValue meta : player.getMetadata("staffchat")) {
                if (meta.asBoolean()) return true;
            }
        }
        return false;
    }

    private void sendGlobalMessage(Player player, String prefix, String suffix, String message) {
        boolean senderBypass = player.hasPermission("examess.chat.chat.global.bypass");

        Component chatMessageClean = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatGlobal());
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

    private void sendWhisperMessage(Player player, String prefix, String suffix, String message) {
        Component chatMessage = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatWhisper());
        Component maskedMessage = buildIgnoredComponent(player, chatMessage);
        int radius = 5;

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

    private void sendLocalMessage(Player player, String prefix, String suffix, String message) {
        boolean senderBypass = player.hasPermission("examess.chat.chat.local.bypass");

        Component chatMessageClean = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatLocal());
        Component maskedMessage = buildIgnoredComponent(player, chatMessageClean);
        double radius = 100;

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

    private Component buildChatComponent(Player player, String prefix, String suffix, String message, String format) {
        String rawNick = nickAPIOptional.getNickOrName(player);
        if (rawNick.isEmpty()) {
            rawNick = player.getName();
        }

        Component nickComponent = MM.deserialize(rawNick)
                .hoverEvent(HoverEvent.showText(Component.text("Написать в ЛС")))
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "));

        String parcedFormat = format;
        if (plugin.isPlaceholderApiEnabled()){
            parcedFormat = PlaceholderAPI.setPlaceholders(player, parcedFormat);
        }

        return MM.deserialize(parcedFormat,
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("prefix", prefix),
                Placeholder.parsed("suffix", suffix),
                Placeholder.unparsed("message", message)
        );
    }

    private static class NickAPIOptional {
        private final boolean isAvailable;

        NickAPIOptional() {
            this.isAvailable = checkNickAPIAvailable();
        }

        private boolean checkNickAPIAvailable() {
            try {
                Class.forName("pl.mqsla.mqaio.nick.api.NickAPIProvider");
                return true;
            } catch (ClassNotFoundException e) {
                return false;
            }
        }

        String getNickOrName(Player player) {
            if (!isAvailable) {
                return player.getName();
            }

            try {
                Class<?> nickAPIProviderClass = Class.forName("pl.mqsla.mqaio.nick.api.NickAPIProvider");
                Object instance = nickAPIProviderClass.getField("INSTANCE").get(null);
                Object nickAPI = instance.getClass().getMethod("get").invoke(instance);

                if (nickAPI == null) {
                    return player.getName();
                }

                Object result = nickAPI.getClass().getMethod("getNickOrName", Player.class).invoke(nickAPI, player);
                return result != null ? result.toString() : player.getName();
            } catch (Exception e) {
                return player.getName();
            }
        }
    }
}
