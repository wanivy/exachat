package gg.examess.chat.commands.msg;

import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import gg.examess.chat.Permissions;
import gg.examess.chat.Scheduler;
import gg.examess.chat.managers.IgnoreManager;
import gg.examess.chat.managers.MessageParser;
import gg.examess.chat.managers.NicknameComponentFactory;
import gg.examess.chat.managers.VanishStaffManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;

final class PrivateMessages {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Map<UUID, CompletableFuture<Void>> pending = new ConcurrentHashMap<>();

    private PrivateMessages() {
    }

    static void send(MainPaper plugin, Player sender, Player target, String message, boolean sounds) {
        enqueue(plugin, sender, done -> sendNow(plugin, sender, target, message, sounds, done));
    }

    static void reply(MainPaper plugin, Player sender, String message) {
        enqueue(plugin, sender, done -> {
            MainConfig cfg = MainConfig.getInstance();
            UUID targetId = MsgCommand.lastTarget.get(sender.getUniqueId());
            if (targetId == null) {
                sender.sendMessage(MM.deserialize(cfg.replyNoTarget()));
                done.complete(null);
                return;
            }
            Player target = Bukkit.getPlayer(targetId);
            if (target == null) {
                String name = Bukkit.getOfflinePlayer(targetId).getName();
                sendError(plugin, sender, cfg.msgTargetOffline(),
                        name != null ? name : targetId.toString(), done);
                return;
            }
            sendNow(plugin, sender, target, message, false, done);
        });
    }

    private static void enqueue(MainPaper plugin, Player sender, Consumer<CompletableFuture<Void>> action) {
        UUID senderId = sender.getUniqueId();
        CompletableFuture<Void> done = new CompletableFuture<>();
        CompletableFuture<Void> previous = pending.put(senderId, done);
        done.whenComplete((unused, failure) -> pending.remove(senderId, done));
        Runnable start = () -> schedule(plugin, sender, done, () -> action.accept(done), () -> done.complete(null));
        if (previous == null) {
            start.run();
        } else {
            previous.whenComplete((unused, failure) -> start.run());
        }
    }

    private static void sendNow(MainPaper plugin, Player sender, Player target, String message,
                                boolean sounds, CompletableFuture<Void> done) {
        MainConfig cfg = MainConfig.getInstance();
        UUID senderId = sender.getUniqueId();
        UUID targetId = target.getUniqueId();
        String targetName = target.getName();
        if (senderId.equals(targetId)) {
            sendError(plugin, sender, cfg.msgTargetIsYou(), targetName, done);
            return;
        }

        boolean canSeeVanished = sender.hasPermission(Permissions.VANISH_SEE);
        Runnable offline = () -> sendError(plugin, sender, cfg.msgTargetOffline(), targetName, done);
        schedule(plugin, target, done, () -> {
            if (!canReceive(senderId, target, canSeeVanished)) {
                offline.run();
                return;
            }
            if (blocked(plugin, sender, senderId, targetId, targetName, cfg, done)) return;

            schedule(plugin, sender, done, () -> {
                String senderName = sender.getName();
                Component nickname = NicknameComponentFactory.build(plugin.getNickAPIOptional(),
                        sender, "", cfg.nicknameHoverLines(), plugin.isPlaceholderApiEnabled());
                MessageParser.parseAsync(sender, message, Permissions.UTILS_MINIMESSAGE,
                                plugin.getNickAPIOptional(), plugin.isPlaceholderApiEnabled())
                        .whenComplete((parsed, failure) -> {
                            if (failure != null) {
                                fail(plugin, done, failure);
                                return;
                            }
                            guard(plugin, done, () -> {
                                Component toTarget = MM.deserialize(cfg.msgFormatTarget() + " ",
                                        Placeholder.component("player", nickname),
                                        Placeholder.unparsed("target", targetName),
                                        Placeholder.component("message", parsed));
                                Component toSender = MM.deserialize(cfg.msgFormatPlayer() + " ",
                                        Placeholder.unparsed("player", senderName),
                                        Placeholder.unparsed("target", targetName),
                                        Placeholder.component("message", parsed));

                                schedule(plugin, target, done, () -> {
                                    if (!canReceive(senderId, target, canSeeVanished)) {
                                        offline.run();
                                        return;
                                    }
                                    if (blocked(plugin, sender, senderId, targetId, targetName, cfg, done)) return;
                                    target.sendMessage(toTarget);
                                    MsgCommand.lastTarget.put(senderId, targetId);
                                    MsgCommand.lastTarget.put(targetId, senderId);
                                    if (sounds) {
                                        playSound(target, cfg.msgSoundReceiveEnabled(), cfg.msgSoundReceive(),
                                                cfg.msgSoundVolume(), cfg.msgSoundPitch());
                                    }
                                    Bukkit.getConsoleSender().sendMessage(toSender);
                                    schedule(plugin, sender, done, () -> {
                                        sender.sendMessage(toSender);
                                        if (sounds) {
                                            playSound(sender, cfg.msgSoundSentEnabled(), cfg.msgSoundSent(),
                                                    cfg.msgSoundVolume(), cfg.msgSoundPitch());
                                        }
                                        done.complete(null);
                                    }, () -> done.complete(null));
                                }, offline);
                            });
                        });
            }, () -> done.complete(null));
        }, offline);
    }

    private static void schedule(MainPaper plugin, Player player, CompletableFuture<Void> done,
                                 Runnable action, Runnable retired) {
        guard(plugin, done, () -> Scheduler.runEntity(player,
                () -> guard(plugin, done, action), () -> guard(plugin, done, retired)));
    }

    private static void guard(MainPaper plugin, CompletableFuture<Void> done, Runnable action) {
        if (done.isDone()) return;
        try {
            action.run();
        } catch (RuntimeException | Error failure) {
            fail(plugin, done, failure);
            if (failure instanceof Error error) throw error;
        }
    }

    private static void fail(MainPaper plugin, CompletableFuture<Void> done, Throwable failure) {
        done.complete(null);
        plugin.getLogger().log(Level.WARNING, "Failed to send a private message", failure);
    }

    private static boolean canReceive(UUID senderId, Player target, boolean canSeeVanished) {
        return !VanishStaffManager.getInstance().isVanished(target) || canSeeVanished
                || target.getUniqueId().equals(MsgCommand.lastTarget.get(senderId));
    }

    private static boolean blocked(MainPaper plugin, Player sender, UUID senderId, UUID targetId,
                                   String targetName, MainConfig cfg, CompletableFuture<Void> done) {
        IgnoreManager ignores = IgnoreManager.getInstance();
        if (ignores.isIgnored(targetId, senderId)) {
            sendError(plugin, sender, cfg.ignoreBlockedSender(), targetName, done);
            return true;
        }
        if (ignores.isIgnored(senderId, targetId)) {
            sendError(plugin, sender, cfg.ignoreBlockedTarget(), targetName, done);
            return true;
        }
        return false;
    }

    private static void sendError(MainPaper plugin, Player sender, String format, String targetName,
                                  CompletableFuture<Void> done) {
        Component error = MM.deserialize(format, Placeholder.unparsed("player", targetName));
        schedule(plugin, sender, done, () -> {
            sender.sendMessage(error);
            done.complete(null);
        }, () -> done.complete(null));
    }

    private static void playSound(Player player, boolean enabled, String sound, float volume, float pitch) {
        if (enabled && sound != null) {
            player.playSound(player.getLocation(), sound, volume, pitch);
        }
    }
}
