package gg.examess.chat.managers;

import gg.examess.chat.MainConfig;
import gg.examess.chat.MainPaper;
import gg.examess.chat.Scheduler;
import gg.examess.chat.managers.ext.apis.NickAPIOptional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class MessageParser {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Pattern URL_PATTERN = Pattern.compile(
            "(https?://\\S+|www\\.\\S+\\.\\S+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern DISPLAY_STRIP_PATTERN = Pattern.compile(
            "^(https?://)?(www\\.)?", Pattern.CASE_INSENSITIVE);

    public static CompletableFuture<Component> parseAsync(Player sender, String rawMessage, String minimessagePermission,
                                  NickAPIOptional nickAPIOptional, boolean placeholdersEnabled) {
        Component result = sender.hasPermission(minimessagePermission)
                ? linkify(MM.deserialize(rawMessage))
                : linkifyPlain(rawMessage);

        return highlightMentionsAsync(result, sender.getUniqueId(), nickAPIOptional, placeholdersEnabled);
    }

    private static Component linkifyPlain(String message) {
        Matcher matcher = URL_PATTERN.matcher(message);
        Component result = Component.empty();
        int last = 0;

        while (matcher.find()) {
            if (matcher.start() > last) {
                result = result.append(Component.text(message.substring(last, matcher.start())));
            }
            result = result.append(buildLink(matcher.group()));
            last = matcher.end();
        }

        if (last < message.length()) {
            result = result.append(Component.text(message.substring(last)));
        }

        return result;
    }

    private static Component linkify(Component base) {
        return base.replaceText(TextReplacementConfig.builder()
                .match(URL_PATTERN)
                .replacement((matchResult, _) -> buildLink(matchResult.group()))
                .build());
    }

    private static CompletableFuture<Component> highlightMentionsAsync(
            Component base, UUID senderId, NickAPIOptional nickAPIOptional, boolean placeholdersEnabled) {
        Map<String, Player> online = new LinkedHashMap<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            online.put(player.getName().toLowerCase(Locale.ROOT), player);
        }
        if (online.isEmpty()) {
            return CompletableFuture.completedFuture(base);
        }

        String namesPattern = online.keySet().stream()
                .map(Pattern::quote)
                .collect(Collectors.joining("|"));
        Pattern mentionPattern = Pattern.compile("\\b(" + namesPattern + ")\\b", Pattern.CASE_INSENSITIVE);
        Matcher matcher = mentionPattern.matcher(PlainTextComponentSerializer.plainText().serialize(base));
        Map<String, CompletableFuture<Component>> mentions = new LinkedHashMap<>();
        while (matcher.find()) {
            String name = matcher.group().toLowerCase(Locale.ROOT);
            mentions.computeIfAbsent(name, ignored -> {
                CompletableFuture<Component> rendered = new CompletableFuture<>();
                Player target = online.get(name);
                Scheduler.runEntity(target, () -> {
                    try {
                        if (!target.isOnline() || VanishStaffManager.getInstance().isVanished(target)) {
                            rendered.complete(null);
                            return;
                        }
                        MainConfig cfg = MainConfig.getInstance();
                        Component nickname = NicknameComponentFactory.build(
                                nickAPIOptional, target, cfg.mentionColor(),
                                cfg.nicknameHoverLines(), placeholdersEnabled);
                        if (cfg.mentionSoundEnabled()
                                && !IgnoreManager.getInstance().isIgnored(target.getUniqueId(), senderId)) {
                            target.playSound(target.getLocation(), cfg.mentionSound(),
                                    cfg.mentionSoundVolume(), cfg.mentionSoundPitch());
                        }
                        rendered.complete(nickname);
                    } catch (RuntimeException exception) {
                        MainPaper.plugin.getLogger().log(Level.WARNING,
                                "Не удалось обработать упоминание игрока " + name, exception);
                        rendered.complete(null);
                    }
                }, () -> rendered.complete(null));
                return rendered;
            });
        }
        if (mentions.isEmpty()) {
            return CompletableFuture.completedFuture(base);
        }

        return CompletableFuture.allOf(mentions.values().toArray(CompletableFuture[]::new))
                .thenApply(ignored -> base.replaceText(TextReplacementConfig.builder()
                        .match(mentionPattern)
                        .replacement((matchResult, component) -> {
                            CompletableFuture<Component> rendered =
                                    mentions.get(matchResult.group().toLowerCase(Locale.ROOT));
                            Component nickname = rendered == null ? null : rendered.getNow(null);
                            return nickname == null ? component : nickname;
                        })
                        .build()));
    }

    private static Component buildLink(String rawUrl) {
        String url = rawUrl.replace("<", "").replace(">", "");
        if (url.isEmpty()) {
            return Component.text(rawUrl);
        }

        String href = url.toLowerCase().startsWith("http") ? url : "https://" + url;
        String display = DISPLAY_STRIP_PATTERN.matcher(url).replaceFirst("");

        int slashIndex = display.indexOf('/');
        if (slashIndex != -1) {
            display = display.substring(0, slashIndex);
        }

        MainConfig cfg = MainConfig.getInstance();

        TextColor color = MM.deserialize(cfg.linkColor() + "x").color();
        Component text = Component.text(display).color(color);
        if (cfg.linkUnderline()) {
            text = text.decorate(TextDecoration.UNDERLINED);
        }

        Component hoverText = MM.deserialize(cfg.linkHoverText(), Placeholder.parsed("url", href));

        try {
            text = text.clickEvent(ClickEvent.openUrl(href));
        } catch (IllegalArgumentException ignored) {
            return text.hoverEvent(HoverEvent.showText(hoverText));
        }

        return text.hoverEvent(HoverEvent.showText(hoverText));
    }
}