package pl.mqsla.mqaio.chat;

import org.bukkit.configuration.file.FileConfiguration;
import pl.mqsla.mqaio.chat.managers.AnnouncementManager;
import pl.mqsla.mqaio.chat.managers.ConfigManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainConfig {

    private static MainConfig instance;
    private final MainPaper plugin;

    private MainConfig(MainPaper plugin) {
        this.plugin = plugin;
    }

    public static MainConfig getInstance() { return instance; }

    public static void init(MainPaper plugin) {
        instance = new MainConfig(plugin);
    }

    public void reload() {
        ConfigManager.getInstance().reloadAll();
    }

    private FileConfiguration chat() { return ConfigManager.getInstance().get("chat.yml"); }
    private FileConfiguration filter() { return ConfigManager.getInstance().get("filter.yml"); }
    private FileConfiguration discord() { return ConfigManager.getInstance().get("discord.yml"); }
    private FileConfiguration listeners() { return ConfigManager.getInstance().get("listeners.yml"); }
    private FileConfiguration commands() { return ConfigManager.getInstance().get("commands.yml"); }
    private FileConfiguration magma() { return ConfigManager.getInstance().get("magma.yml"); }
    private FileConfiguration announcements() { return ConfigManager.getInstance().get("announcements.yml"); }

    public String joinMessageReturning() { return chat().getString("join.hasPlayedBefore", ""); }
    public String joinMessageFirstTime() { return chat().getString("join.firstTime", ""); }
    public String quitMessage() { return chat().getString("quit.format", ""); }

    public String chatFormatGlobal() { return chat().getString("global.format", ""); }
    public boolean chatGlobalEnabled() { return chat().getBoolean("global.toggle", true); }
    public String chatFormatLocal() { return chat().getString("local.format", ""); }
    public boolean chatLocalEnabled() { return chat().getBoolean("local.toggle", true); }
    public String chatFormatWhisper() { return chat().getString("whisper.format", ""); }
    public boolean chatWhisperEnabled() { return chat().getBoolean("whisper.toggle", true); }

    public List<AnnouncementManager.AnnouncementEntry> announcementEntries() {
        List<AnnouncementManager.AnnouncementEntry> result = new ArrayList<>();
        List<?> list = announcements().getList("announcements");
        if (list == null) return result;
        for (Object obj : list) {
            if (!(obj instanceof Map<?, ?> rawMap)) continue;
            String name = getString(rawMap, "name", "");
            String message = getString(rawMap, "message", "");
            String cron = getString(rawMap, "cron", "");
            boolean enabled = getBoolean(rawMap, "enabled", true);
            if (!name.isEmpty() && !message.isEmpty() && !cron.isEmpty()) {
                result.add(new AnnouncementManager.AnnouncementEntry(name, message, cron, enabled));
            }
        }
        return result;
    }

    private String getString(Map<?, ?> map, String key, String def) {
        Object val = map.get(key);
        return val instanceof String s ? s : def;
    }

    private boolean getBoolean(Map<?, ?> map, String key, boolean def) {
        Object val = map.get(key);
        if (val instanceof Boolean b) return b;
        if (val instanceof String s) return Boolean.parseBoolean(s);
        return def;
    }

    public boolean discordEnabled() { return discord().getBoolean("enabled", false); }
    public String discordGlobalChannel() { return discord().getString("global_channel", "global"); }
    public String discordLocalChannel() { return discord().getString("local_channel", "local"); }
    public String discordWhisperChannel() { return discord().getString("whisper_channel", ""); }

    public String titleReturningMain() { return listeners().getString("title.hasPlayedBefore.title", ""); }
    public String titleReturningSubtitle() { return listeners().getString("title.hasPlayedBefore.subtitle", ""); }
    public String titleFirstTimeMain() { return listeners().getString("title.firstTime.title", ""); }
    public String titleFirstTimeSubtitle() { return listeners().getString("title.firstTime.subtitle", ""); }
    public int titleFadeIn() { return listeners().getInt("title.fadeIn", 1); }
    public int titleStay() { return listeners().getInt("title.stay", 5); }
    public int titleFadeOut() { return listeners().getInt("title.fadeOut", 1); }

    public boolean titleReturningEnabled() { return listeners().getBoolean("title.hasPlayedBefore.toggle", false); }
    public boolean titleFirstTimeEnabled() { return listeners().getBoolean("title.firstTime.toggle", false); }
    public boolean newsLineEnabled() { return listeners().getBoolean("newsline.toggle", false); }
    public long newsLineDelayTicks() { return listeners().getLong("newsline.delayTicks", 40); }
    public List<String> newsLineMessages() { return listeners().getStringList("newsline.newsLine"); }
    public boolean tutorialEnabled() { return listeners().getBoolean("tutorial.toggle", false); }
    public List<String> tutorialLines() { return listeners().getStringList("tutorial.format"); }

    public boolean soundFirstTimeEnabled() { return listeners().getBoolean("sound.firstTime.toggle", false); }
    public String soundFirstTime() { return listeners().getString("sound.firstTime.playSound", "entity.player.levelup"); }
    public boolean soundReturningEnabled() { return listeners().getBoolean("sound.hasPlayedBefore.toggle", false); }
    public String soundReturning() { return listeners().getString("sound.hasPlayedBefore.playSound", "entity.villager.yes"); }
    public float soundVolume() { return (float) listeners().getDouble("sound.volume", 1.0); }
    public float soundPitch() { return (float) listeners().getDouble("sound.pitch", 1.0); }

    public boolean autoSpawnEnabled() { return listeners().getBoolean("autoSpawn.toggle", false); }

    public String msgFormatTarget() { return commands().getString("msg.target", ""); }
    public String msgFormatPlayer() { return commands().getString("msg.player", ""); }
    public String msgSoundSent() { return commands().getString("msg.sound.sent.play", "entity.experience_orb.pickup"); }
    public String msgSoundReceive() { return commands().getString("msg.sound.receive.play", "entity.experience_orb.pickup"); }
    public float msgSoundVolume() { return (float) commands().getDouble("msg.sound.volume", 1.0); }
    public float msgSoundPitch() { return (float) commands().getDouble("msg.sound.pitch", 1.0); }
    public boolean msgSoundSentEnabled() { return commands().getBoolean("msg.sound.sent.toggle", false); }
    public boolean msgSoundReceiveEnabled() { return commands().getBoolean("msg.sound.receive.toggle", true); }
    public String msgInfo() { return commands().getString("msg.info", ""); }
    public String msgTargetOffline() { return commands().getString("msg.targetOffline", ""); }
    public String msgConsoleError() { return commands().getString("msg.consoleError", ""); }
    public String replyInfo() { return commands().getString("reply.info", ""); }
    public String replyNoTarget() { return commands().getString("reply.noTarget", ""); }
    public String replyConsoleError() { return commands().getString("reply.consoleError", ""); }

    public String ignoreConsoleError() { return commands().getString("ignore.consoleError", ""); }
    public String ignoreSelf() { return commands().getString("ignore.self", ""); }
    public String ignoreNotFound() { return commands().getString("ignore.notFound", ""); }
    public String ignoreAdded() { return commands().getString("ignore.added", ""); }
    public String ignoreRemoved() { return commands().getString("ignore.removed", ""); }
    public String ignoreListEmpty() { return commands().getString("ignore.listEmpty", ""); }
    public String ignoreListHeader() { return commands().getString("ignore.listHeader", ""); }
    public String ignoreListEntry() { return commands().getString("ignore.listEntry", ""); }
    public String ignoreBlockedSender() { return commands().getString("ignore.blockedSender", ""); }
    public String ignoreBlockedTarget() { return commands().getString("ignore.blockedTarget", ""); }
    public String ignoredMessageHint() {
        return commands().getString("ignore.ignoredMessageHint",
                "<dark_gray>[<gray>Сообщение от игнорируемого игрока <gold><player><gray>] <dark_gray>(наведите для просмотра)");
    }

    public String doConsoleError() { return commands().getString("do.consoleError", ""); }
    public String doInfo() { return commands().getString("do.info", ""); }
    public String doFormat() { return commands().getString("do.format", ""); }
    public int doRadius() { return commands().getInt("do.radius", 50); }

    public String tryConsoleError() { return commands().getString("try.consoleError", ""); }
    public String tryInfo() { return commands().getString("try.info", ""); }
    public String tryFormat() { return commands().getString("try.format", ""); }
    public List<String> tryResults() {
        List<String> raw = commands().getStringList("try.results");
        boolean isPercentFormat = raw.stream().anyMatch(s -> s.contains(":"));
        if (!isPercentFormat) return raw;

        List<String> expanded = new ArrayList<>();
        for (String entry : raw) {
            int colonIdx = entry.lastIndexOf(':');
            if (colonIdx < 0) {
                expanded.add(entry);
                continue;
            }
            String text = entry.substring(0, colonIdx);
            String percentStr = entry.substring(colonIdx + 1).replace("%", "").trim();
            int weight;
            try {
                weight = Integer.parseInt(percentStr);
            } catch (NumberFormatException e) {
                weight = 1;
            }
            for (int i = 0; i < weight; i++) {
                expanded.add(text);
            }
        }
        return expanded;
    }
    public int tryRadius() { return commands().getInt("try.radius", 32); }

    public String diceConsoleError() { return commands().getString("dice.consoleError", ""); }
    public String diceInfo() { return commands().getString("dice.info", ""); }
    public String diceInfoMax() { return commands().getString("dice.info_max", ""); }
    public int diceMaxRolls() { return commands().getInt("dice.maxRolls", 10); }
    public List<String> diceResults() { return commands().getStringList("dice.results"); }
    public String diceFormat() { return commands().getString("dice.format", ""); }
    public int diceRadius() { return commands().getInt("dice.radius", 32); }

    public String reloadSuccess() { return commands().getString("reload.success", ""); }
    public String reloadNoPermission() { return commands().getString("reload.noPermission", ""); }

    public boolean advancementMessagesEnabled() { return magma().getBoolean("AdvancementListenerMessage.toggle", false); }
    public boolean deathMessagesEnabled() { return magma().getBoolean("DeathListenerMessage.toggle", false); }

    public boolean playerKickEnabled() { return magma().getBoolean("PlayerKick.toggle", true); }

    public String setSpawnConsoleError() { return commands().getString("utils.setspawn.consoleError", ""); }
    public String setSpawnNoPermission() { return commands().getString("utils.setspawn.noPermission", ""); }
    public String setSpawnInfo() { return commands().getString("utils.setspawn.info", ""); }
    public String setSpawnSuccess() { return commands().getString("utils.setspawn.success", ""); }

    public String spawnConsoleError() { return commands().getString("utils.spawn.consoleError", ""); }
    public String spawnNoPermission() { return commands().getString("utils.spawn.noPermission", ""); }
    public String spawnInfo() { return commands().getString("utils.spawn.info", ""); }
    public String spawnSuccess() { return commands().getString("utils.spawn.tpSuccess", ""); }
    public String getSpawnLocationRaw() { return commands().getString("utils.spawn.location", null); }
    public void setSpawnLocationRaw(String worldName, double x, double y, double z, float yaw, float pitch) {
        String value = worldName + ":" + x + "," + y + "," + z + "," + yaw + "," + pitch;
        commands().set("utils.spawn.location", value);
        ConfigManager.getInstance().save("commands.yml");
    }
}
