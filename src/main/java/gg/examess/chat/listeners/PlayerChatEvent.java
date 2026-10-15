package gg.examess.chat.listeners;

import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import gg.examess.chat.Permissions;
import gg.examess.chat.PlayerMessages;
import gg.examess.chat.Scheduler;
import gg.examess.chat.managers.*;
import gg.examess.chat.managers.ext.apis.DiscordManager;
import gg.examess.chat.managers.ext.apis.LuckPermsManager;
import gg.examess.chat.managers.ext.apis.NickAPIOptional;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;

public class PlayerChatEvent implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final MainPaper plugin;
    private final Map<UUID, CompletableFuture<Void>> pendingMessages = new ConcurrentHashMap<>();
    public final NickAPIOptional nickAPIOptional;

    public PlayerChatEvent(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChat(AsyncChatEvent event) {
        if (event.isCancelled()) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        String message = PlainTextComponentSerializer.plainText().serialize(event.message());
        enqueueChat(player, message);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        pendingMessages.remove(event.getPlayer().getUniqueId());
    }

    private void enqueueChat(Player player, String message) {
        UUID playerId = player.getUniqueId();
        CompletableFuture<Void> completion = new CompletableFuture<>();
        CompletableFuture<Void> previous = pendingMessages.put(playerId, completion);
        completion.whenComplete((ignored, error) -> {
            pendingMessages.remove(playerId, completion);
            if (error != null) {
                plugin.getLogger().log(Level.WARNING, "Could not render chat message", error);
            }
        });

        CompletableFuture<Void> ready = previous == null ? CompletableFuture.completedFuture(null) : previous;
        ready.whenComplete((ignored, previousError) -> Scheduler.runEntity(player, () -> {
            try {
                handleChat(player, message).whenComplete((result, error) -> {
                    if (error == null) completion.complete(null);
                    else completion.completeExceptionally(error);
                });
            } catch (Exception error) {
                completion.completeExceptionally(error);
            }
        }, () -> completion.complete(null)));
    }

    private CompletableFuture<Void> handleChat(Player player, String message) {
        if (!player.isOnline()) return CompletableFuture.completedFuture(null);

        String prefix = LuckPermsManager.getInstance().getPlayerPrefix(player);
        String suffix = LuckPermsManager.getInstance().getPlayerSuffix(player);
        if (VanishStaffManager.getInstance().isInStaffChat(player)) {
            if (message.isEmpty()) return CompletableFuture.completedFuture(null);
            return sendLocalMessage(player, prefix, suffix, message);
        }

        String cleanMessage = message.startsWith("!") || message.startsWith("~")
                ? message.substring(1).trim()
                : message.trim();

        if (cleanMessage.isEmpty()) {
            player.sendMessage(MM.deserialize(MainConfig.getInstance().chatLengthError()));
            return CompletableFuture.completedFuture(null);
        }

        if (message.startsWith("~")) {
            if (!MainConfig.getInstance().chatWhisperEnabled()) {
                player.sendMessage(MM.deserialize(MainConfig.getInstance().chatWhisperDisabled()));
                return CompletableFuture.completedFuture(null);
            }
            return sendWhisperMessage(player, prefix, suffix, cleanMessage);
        }

        boolean globalEnabled = MainConfig.getInstance().chatGlobalEnabled();
        boolean localEnabled = MainConfig.getInstance().chatLocalEnabled();

        if (!localEnabled) {
            if (!globalEnabled) {
                player.sendMessage(MM.deserialize(MainConfig.getInstance().chatDisabled()));
                return CompletableFuture.completedFuture(null);
            }
            return sendGlobalMessage(player, prefix, suffix, cleanMessage);
        }

        if (message.startsWith("!") && globalEnabled) {
            return sendGlobalMessage(player, prefix, suffix, cleanMessage);
        }
        return sendLocalMessage(player, prefix, suffix, cleanMessage);
    }

    private CompletableFuture<Void> sendGlobalMessage(Player player, String prefix, String suffix, String message) {
        boolean senderBypass = player.hasPermission(Permissions.GLOBAL_BYPASS);
        UUID senderId = player.getUniqueId();

        return renderChatMessage(player, prefix, suffix, message, MainConfig.getInstance().chatFormatGlobal(), chatMessage -> {
            Component maskedMessage = buildIgnoredComponent(player, chatMessage);
            Bukkit.getConsoleSender().sendMessage(chatMessage);

            for (Player recipient : List.copyOf(Bukkit.getOnlinePlayers())) {
                Scheduler.runEntity(recipient, () -> {
                    if (!recipient.isOnline()) return;
                    UUID recipientId = recipient.getUniqueId();
                    boolean isOwnMessage = recipientId.equals(senderId);
                    if (!senderBypass && !isOwnMessage
                            && !ChatPreferencesManager.getInstance().isGlobalEnabled(recipientId)) return;

                    recipient.sendMessage(IgnoreManager.getInstance().isIgnored(recipientId, senderId)
                            ? maskedMessage : chatMessage);
                });
            }
            DiscordManager.getInstance().sendGlobalChatMessage(player, message);
        });
    }

    private CompletableFuture<Void> sendWhisperMessage(Player player, String prefix, String suffix, String message) {
        double radius = MainConfig.getInstance().chatWhisperRadius();
        Location origin = player.getLocation();
        UUID senderId = player.getUniqueId();

        return renderChatMessage(player, prefix, suffix, message, MainConfig.getInstance().chatFormatWhisper(), chatMessage -> {
            Component maskedMessage = buildIgnoredComponent(player, chatMessage);
            Bukkit.getConsoleSender().sendMessage(chatMessage);

            PlayerMessages.forEachNearby(origin, radius, recipient ->
                    recipient.sendMessage(IgnoreManager.getInstance().isIgnored(recipient.getUniqueId(), senderId)
                            ? maskedMessage : chatMessage));
            DiscordManager.getInstance().sendWhisperChatMessage(player, message);
        });
    }

    private CompletableFuture<Void> sendLocalMessage(Player player, String prefix, String suffix, String message) {
        boolean senderBypass = player.hasPermission(Permissions.LOCAL_BYPASS);
        double radius = MainConfig.getInstance().chatLocalRadius();
        Location origin = player.getLocation();
        UUID senderId = player.getUniqueId();
        String coords = "[" + origin.getWorld().getName() + " "
                + (int) origin.getX() + "x "
                + (int) origin.getY() + "y "
                + (int) origin.getZ() + "z]";

        return renderChatMessage(player, prefix, suffix, message, MainConfig.getInstance().chatFormatLocal(), chatMessage -> {
            Component maskedMessage = buildIgnoredComponent(player, chatMessage);
            Bukkit.getConsoleSender().sendMessage(Component.text(coords + " ").append(chatMessage));

            PlayerMessages.forEachNearby(origin, radius, recipient -> {
                UUID recipientId = recipient.getUniqueId();
                boolean isOwnMessage = recipientId.equals(senderId);
                if (!senderBypass && !isOwnMessage
                        && !ChatPreferencesManager.getInstance().isLocalEnabled(recipientId)) return;

                recipient.sendMessage(IgnoreManager.getInstance().isIgnored(recipientId, senderId)
                        ? maskedMessage : chatMessage);
            });
            DiscordManager.getInstance().sendLocalChatMessage(player, message);
        });
    }

    private Component buildIgnoredComponent(Player sender, Component originalMessage) {
        String hintFormat = MainConfig.getInstance().ignoredMessageHint();
        String senderName = sender.getName();
        return MM.deserialize(hintFormat, Placeholder.parsed("player", senderName))
                .hoverEvent(HoverEvent.showText(originalMessage));
    }

    private CompletableFuture<Void> renderChatMessage(Player player, String prefix, String suffix, String message,
                                                       String format, Consumer<Component> onReady) {
        Component nickComponent = NicknameComponentFactory.build(
                nickAPIOptional, player, "", MainConfig.getInstance().nicknameHoverLines(), plugin.isPlaceholderApiEnabled());

        String parsedFormat = plugin.isPlaceholderApiEnabled()
                ? PlaceholderAPI.setPlaceholders(player, format) : format;

        return MessageParser.parseAsync(player, message, Permissions.UTILS_MINIMESSAGE,
                        nickAPIOptional, plugin.isPlaceholderApiEnabled())
                .thenCompose(parsedMessage -> {
                    CompletableFuture<Void> delivered = new CompletableFuture<>();
                    Scheduler.runEntity(player, () -> {
                        try {
                            if (player.isOnline()) {
                                onReady.accept(MM.deserialize(parsedFormat,
                                        Placeholder.component("player", nickComponent),
                                        Placeholder.parsed("prefix", prefix),
                                        Placeholder.parsed("suffix", suffix),
                                        Placeholder.component("message", parsedMessage)));
                            }
                            delivered.complete(null);
                        } catch (Exception error) {
                            delivered.completeExceptionally(error);
                        }
                    }, () -> delivered.complete(null));
                    return delivered;
                });
    }
}
