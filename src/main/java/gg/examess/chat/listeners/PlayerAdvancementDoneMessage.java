package gg.examess.chat.listeners;

import gg.examess.chat.MainPaper;
import gg.examess.chat.managers.ext.apis.LuckPermsManager;
import gg.examess.chat.managers.ext.apis.NickAPIOptional;
import gg.examess.chat.managers.NicknameComponentFactory;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgument;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import gg.examess.chat.MainConfig;

import java.util.ArrayList;
import java.util.List;

public class PlayerAdvancementDoneMessage implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final MainPaper plugin;
    private final NickAPIOptional nickAPIOptional;

    public PlayerAdvancementDoneMessage(MainPaper plugin) {
        this.plugin = plugin;
        this.nickAPIOptional = plugin.getNickAPIOptional();
    }

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        if (!MainConfig.getInstance().advancementMessagesEnabled()) return;

        String key = event.getAdvancement().getKey().getKey();
        if (key.startsWith("recipes/") || key.endsWith("/root")) return;

        Component originalMessage = event.message();
        if (originalMessage == null) return;

        Player player = event.getPlayer();

        String parsedFormat = MainConfig.getInstance().advancementFormat();
        if (plugin.isPlaceholderApiEnabled()){
            parsedFormat = PlaceholderAPI.setPlaceholders(player, parsedFormat);
        }

        String prefix = LuckPermsManager.getInstance().getPlayerPrefix(player);
        String suffix = LuckPermsManager.getInstance().getPlayerSuffix(player);

        Component nickComponent = NicknameComponentFactory.build(
                nickAPIOptional, player, MainConfig.getInstance().advancementNickColor(),
                MainConfig.getInstance().nicknameHoverLines(), plugin.isPlaceholderApiEnabled());

        Component fullAdvancementMessage = originalMessage;
        if (originalMessage instanceof TranslatableComponent translatable) {
            List<TranslationArgument> args = new ArrayList<>(translatable.arguments());
            if (!args.isEmpty()) {
                args.set(0, TranslationArgument.component(nickComponent));
                args.set(1, changeColor(args.get(1), MainConfig.getInstance().advancementNameColor()));
                fullAdvancementMessage = MM.deserialize(MainConfig.getInstance().advancementTextColor()).append(translatable.arguments(args));
            }
        }

        event.message(MM.deserialize(parsedFormat,
                Placeholder.component("player", nickComponent),
                Placeholder.parsed("prefix", prefix),
                Placeholder.parsed("suffix", suffix),
                Placeholder.component("advancement", fullAdvancementMessage)
        ));
    }

    public TranslationArgument changeColor(TranslationArgument arg, String miniMessageColorTag) {
        Component reset = arg.asComponent().color(null);
        Component colored = MM.deserialize(
                miniMessageColorTag + "<arg>",
                Placeholder.component("arg", reset)
        );
        return TranslationArgument.component(colored);
    }
}