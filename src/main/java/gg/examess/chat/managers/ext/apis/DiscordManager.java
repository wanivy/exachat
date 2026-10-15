package gg.examess.chat.managers.ext.apis;

import github.scarsz.discordsrv.DiscordSRV;
import org.bukkit.entity.Player;
import gg.examess.chat.MainPaper;
import gg.examess.chat.MainConfig;

import java.util.logging.Logger;

public class DiscordManager {

    private static volatile DiscordManager instance;
    private final MainPaper plugin;

    private boolean enabled = false;
    private String globalChannelName;
    private String localChannelName;
    private String whisperChannelName;

    private DiscordManager(MainPaper plugin) {
        this.plugin = plugin;
    }

    public static DiscordManager getInstance() {
        return instance;
    }

    public static void init(MainPaper plugin) {
        DiscordManager manager = new DiscordManager(plugin);
        manager.setup();
        instance = manager;
    }

    private void setup() {
        Logger log = plugin.getLogger();
        MainConfig cfg = MainConfig.getInstance();

        if (!cfg.discordEnabled()) {
            log.info("DiscordSRV интеграция отключена в конфиге.");
            return;
        }

        if (plugin.getServer().getPluginManager().getPlugin("DiscordSRV") == null) {
            log.warning("DiscordSRV не найден. Discord интеграция не будет работать.");
            return;
        }

        globalChannelName = cfg.discordGlobalChannel();
        localChannelName = cfg.discordLocalChannel();
        whisperChannelName = cfg.discordWhisperChannel();
        enabled = true;

        log.info("DiscordSRV найден. Каналы: global=\"" + globalChannelName
                + "\", local=\"" + localChannelName
                + "\", whisper=\"" + whisperChannelName + "\".");
    }


    public void sendGlobalChatMessage(Player player, String plainMessage) {
        sendToDiscord(player, plainMessage, globalChannelName);
    }

    public void sendLocalChatMessage(Player player, String plainMessage) {
        sendToDiscord(player, plainMessage, localChannelName);
    }

    public void sendWhisperChatMessage(Player player, String plainMessage) {
        sendToDiscord(player, plainMessage, whisperChannelName);
    }

    private void sendToDiscord(Player player, String plainMessage, String channelName) {
        if (!enabled) return;
        if (channelName == null || channelName.isBlank()) return;

        try {
            DiscordSRV.getPlugin().processChatMessage(player, plainMessage, channelName, false);
        } catch (Exception e) {
            plugin.getLogger().warning("Ошибка отправки в Discord (канал: " + channelName + "): " + e.getMessage());
        }
    }
}