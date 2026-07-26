package gg.examess.chat.managers;

import gg.examess.chat.MainConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageParser {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Pattern URL_PATTERN = Pattern.compile(
            "(https?://\\S+|www\\.\\S+\\.\\S+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern DISPLAY_STRIP_PATTERN = Pattern.compile(
            "^(https?://)?(www\\.)?", Pattern.CASE_INSENSITIVE);

    public static Component parse(Player sender, String rawMessage, String minimessagePermission) {
        if (sender.hasPermission(minimessagePermission)) {
            return linkify(MM.deserialize(rawMessage));
        }
        return linkifyPlain(rawMessage);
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
                .replacement((matchResult, comp) -> buildLink(matchResult.group()))
                .build());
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