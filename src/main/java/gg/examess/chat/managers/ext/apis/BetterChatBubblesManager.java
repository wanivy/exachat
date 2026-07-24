package gg.examess.chat.managers.ext.apis;

import com.maximde.betterchatbubbles.api.events.BubbleCreateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BetterChatBubblesManager implements Listener {

    private static final Pattern huinya_kakayato =
            Pattern.compile("<chat=[0-9a-fA-F\\-]+:([^>]*)>", Pattern.CASE_INSENSITIVE);

    private record Replacement(Pattern pattern, String replacement) {}

    private static final List<Replacement> huinya_zamena = List.of(
            new Replacement(Pattern.compile("(?i)inv|inventory"), "[Инвентарь]"),
            new Replacement(Pattern.compile("(?i)ping"),          "[Пинг]"),
            new Replacement(Pattern.compile("(?i)ender|e"),       "[Эндер-сундук]"),
            new Replacement(Pattern.compile("(?i)item"),          "[Предмет]"),
            new Replacement(Pattern.compile("(?i)loc"),           "[Позиция]"),
            new Replacement(Pattern.compile("(?i)send+"),         "[Перевод]")
    );

    @EventHandler(priority = EventPriority.NORMAL)
    public void onBubbleCreate(BubbleCreateEvent event) {
        String text = event.getChatBubble().getText();
        if (text == null) return;

        String cleanMessage = text.startsWith("!") || text.startsWith("~")
                ? text.substring(1).trim()
                : text.trim();

        Matcher matcher = huinya_kakayato.matcher(cleanMessage);
        String result = matcher.replaceAll(match -> {
            // срезаем ЛЮБОЕ количество двоеточий по краям, не завязываясь на их число
            String content = match.group(1).replaceAll("^:+|:+$", "");
            for (Replacement r : huinya_zamena) {
                if (r.pattern().matcher(content).matches()) {
                    return r.replacement();
                }
            }
            return "[?]";
        });

        if (result.equals(text)) return;
        event.getChatBubble().setText(result);
    }
}
