package pl.mqsla.mqaio.listeners;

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
import pl.mqsla.mqaio.MainPaper;
import pl.mqsla.mqaio.MainConfig;
import pl.mqsla.mqaio.managers.ChatPreferencesManager;
import pl.mqsla.mqaio.managers.DiscordManager;
import pl.mqsla.mqaio.managers.FilterManager;
import pl.mqsla.mqaio.managers.IgnoreManager;
import pl.mqsla.mqaio.managers.LuckPermsManager;
import pl.mqsla.mqaio.nick.api.NickAPI;
import pl.mqsla.mqaio.nick.api.NickAPIProvider;

public class PlayerChatEvent implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final MainPaper plugin;

    public PlayerChatEvent(MainPaper plugin) {
        this.plugin = plugin;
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

        FilterManager filter = FilterManager.getInstance();
        if (filter.isEnabled() && filter.isChatTarget() && !player.hasPermission("mqaio.filter.bypass")) {
            String found = filter.findForbiddenSymbol(cleanMessage);
            if (found != null) {
                String msg = MainConfig.getInstance().filterMessage().replace("<symbol>", found);
                player.sendMessage(MM.deserialize(msg));
                return;
            }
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
        boolean senderBypass = player.hasPermission("mqaio.chat.global.bypass");
        String censoredMessage = FilterManager.getInstance().censorMessage(message);

        Component chatMessageClean = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatGlobal());
        Component chatMessageCensored = buildChatComponent(player, prefix, suffix, censoredMessage, MainConfig.getInstance().chatFormatGlobal());
        Component maskedMessage = buildIgnoredComponent(player, chatMessageClean);

        Bukkit.getConsoleSender().sendMessage(chatMessageClean);

        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean isOwnMessage = p.getUniqueId().equals(player.getUniqueId());
            if (!senderBypass && !isOwnMessage && !ChatPreferencesManager.getInstance().isGlobalEnabled(p.getUniqueId())) continue;

            if (IgnoreManager.getInstance().isIgnored(p.getUniqueId(), player.getUniqueId())) {
                p.sendMessage(maskedMessage);
            } else if (ChatPreferencesManager.getInstance().isFilterEnabled(p.getUniqueId())) {
                p.sendMessage(chatMessageCensored);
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
        boolean senderBypass = player.hasPermission("mqaio.chat.local.bypass");
        String censoredMessage = FilterManager.getInstance().censorMessage(message);

        Component chatMessageClean = buildChatComponent(player, prefix, suffix, message, MainConfig.getInstance().chatFormatLocal());
        Component chatMessageCensored = buildChatComponent(player, prefix, suffix, censoredMessage, MainConfig.getInstance().chatFormatLocal());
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
                    } else if (ChatPreferencesManager.getInstance().isFilterEnabled(p.getUniqueId())) {
                        p.sendMessage(chatMessageCensored);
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
        NickAPI nickAPI = NickAPIProvider.get();
        String rawNick = nickAPI != null ? nickAPI.getNickOrName(player) : player.getName();
        if (rawNick.equals("%mqnick_nick%") || rawNick.isEmpty()) {
            rawNick = player.getName();
        }

        Component nickComponent = MM.deserialize(rawNick)
                .hoverEvent(HoverEvent.showText(Component.text("Написать в ЛС")))
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "));

        return MM.deserialize(format,
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("prefix", prefix),
                Placeholder.parsed("suffix", suffix),
                Placeholder.unparsed("message", message)
        );
    }
}