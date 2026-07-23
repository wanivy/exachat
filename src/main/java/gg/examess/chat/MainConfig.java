package gg.examess.chat;

import org.bukkit.configuration.file.FileConfiguration;
import gg.examess.chat.managers.AnnouncementManager;
import gg.examess.chat.managers.ConfigManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainConfig {

    private static MainConfig instance;

    private MainConfig(MainPaper plugin) {
        ConfigManager.init(plugin);
    }

    public static MainConfig getInstance() { return instance; }

    public static void init(MainPaper plugin) {
        instance = new MainConfig(plugin);
    }

    public void reload() {
        ConfigManager.getInstance().reloadAll();
    }

    private FileConfiguration chat() { return ConfigManager.getInstance().get("chat.yml"); }

    private FileConfiguration discord() { return ConfigManager.getInstance().get("discord.yml"); }
    private FileConfiguration listeners() { return ConfigManager.getInstance().get("listeners.yml"); }
    private FileConfiguration commands() { return ConfigManager.getInstance().get("commands.yml"); }
    private FileConfiguration wfm() { return ConfigManager.getInstance().get("wfm.yml"); }
    private FileConfiguration announcements() { return ConfigManager.getInstance().get("announcements.yml"); }

    public String consoleError() { return commands().getString("console.error", "<red> ⚠ <#FFFDD0>Эта команда доступна только игрокам!"); }

    public String joinMessageReturning() { return chat().getString("join.hasPlayedBefore",
            "[+] <player>"); }
    public String joinMessageFirstTime() { return chat().getString("join.firstTime",
            "[+] <player> присоединился(-ась впервые!"); }
    public String quitMessage() { return chat().getString("quit.format",
            "[-] <player>"); }

    public String chatFormatGlobal() { return chat().getString("global.format",
            "[!] <suffix><prefix> <player> > <message>"); }
    public boolean chatGlobalEnabled() { return chat().getBoolean("global.toggle", true); }
    public String chatFormatLocal() { return chat().getString("local.format",
            "<suffix><prefix> <player> > <message>"); }
    public boolean chatLocalEnabled() { return chat().getBoolean("local.toggle", true); }
    public double chatLocalRadius() { return chat().getDouble("local.radius", 100); }
    public String chatFormatWhisper() { return chat().getString("whisper.format",
            "[*] <suffix><prefix> <player> > <message>"); }
    public boolean chatWhisperEnabled() { return chat().getBoolean("whisper.toggle", true); }
    public double chatWhisperRadius() { return chat().getDouble("whisper.radius", 50); }

    public List<AnnouncementManager.AnnouncementEntry> announcementEntries() {
        List<AnnouncementManager.AnnouncementEntry> result = new ArrayList<>();
        List<?> list = announcements().getList("announcements");
        if (list == null) return result;
        for (Object obj : list) {
            if (!(obj instanceof Map<?, ?> rawMap)) continue;
            String name = getString(rawMap, "name");
            String message = getString(rawMap, "message");
            String cron = getString(rawMap, "cron");
            boolean enabled = getBoolean(rawMap);
            if (!name.isEmpty() && !message.isEmpty() && !cron.isEmpty()) {
                result.add(new AnnouncementManager.AnnouncementEntry(name, message, cron, enabled));
            }
        }
        return result;
    }

    private String getString(Map<?, ?> map, String key) {
        Object val = map.get(key);
        return val instanceof String s ? s : "";
    }

    private boolean getBoolean(Map<?, ?> map) {
        Object val = map.get("enabled");
        if (val instanceof Boolean b) return b;
        if (val instanceof String s) return Boolean.parseBoolean(s);
        return true;
    }

    public boolean discordEnabled() { return discord().getBoolean("enabled", false); }
    public String discordGlobalChannel() { return discord().getString("global-channel", "global"); }
    public String discordLocalChannel() { return discord().getString("local-channel", "local"); }
    public String discordWhisperChannel() { return discord().getString("whisper_channel", "whisper"); }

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

    public boolean autoSpawnEnabled() { return listeners().getBoolean("utils.spawn.autoSpawn", false); }


    public String msgFormatTarget() { return commands().getString("msg.target",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgFormatPlayer() { return commands().getString("msg.player",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgSoundSent() { return commands().getString("msg.sound.sent.play",
            "entity.experience_orb.pickup"); }
    public String msgSoundReceive() { return commands().getString("msg.sound.receive.play",
            "entity.experience_orb.pickup"); }
    public float msgSoundVolume() { return (float) commands().getDouble("msg.sound.volume", 1.0); }
    public float msgSoundPitch() { return (float) commands().getDouble("msg.sound.pitch", 1.0); }
    public boolean msgSoundSentEnabled() { return commands().getBoolean("msg.sound.sent.toggle", false); }
    public boolean msgSoundReceiveEnabled() { return commands().getBoolean("msg.sound.receive.toggle", true); }
    public String msgInfo() { return commands().getString("msg.info",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgTargetOffline() { return commands().getString("msg.targetOffline",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgTargetIsYou() { return commands().getString("msg.targetIsYou", ""); }
    public String replyInfo() { return commands().getString("reply.info",
            "Использование: /reply <сообщение>"); }
    public String replyNoTarget() { return commands().getString("reply.noTarget",
            "Вам некому отвечать"); }
    public String ignoreSelf() { return commands().getString("ignore.self",
            "Вы не можете игнорировать самих себя"); }
    public String ignoreNotFound() { return commands().getString("ignore.notFound",
            "Игрок <player> не найден"); }
    public String ignoreAdded() { return commands().getString("ignore.added",
            "Игрок <player> добавлен в список игнорируемых"); }
    public String ignoreRemoved() { return commands().getString("ignore.removed",
            "Игрок <player> удален из списка игнорируемых"); }
    public String ignoreListEmpty() { return commands().getString("ignore.listEmpty",
            "Список игнорируемых пуст"); }
    public String ignoreListHeader() { return commands().getString("ignore.listHeader",
            "Игнорируемые игроки:"); }
    public String ignoreListEntry() { return commands().getString("ignore.listEntry",
            "<player>"); }
    public String ignoreBlockedSender() { return commands().getString("ignore.blockedSender",
            "Игрок <player> не принимает от вас сообщения"); }
    public String ignoreBlockedTarget() { return commands().getString("ignore.blockedTarget",
            "Вы игнорируете игрока <player>"); }
    public String ignoredMessageHint() {
        return commands().getString("ignore.ignoredMessageHint",
                "<dark_gray>[<gray>Сообщение от игнорируемого игрока <gold><player><gray>] <dark_gray>(наведите для просмотра)");
    }


    public String doInfo() { return commands().getString("do.info",
            "Использование: /do [команда]"); }
    public String doFormat() { return commands().getString("do.format",
            "<player> > <action>:"); }
    public int doRadius() { return commands().getInt("do.radius", 50); }
    public String tryInfo() { return commands().getString("try.info",
            "Использование: /try [команда]"); }
    public String tryFormat() { return commands().getString("try.format",
            "<player> > <action>:"); }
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

     public String diceInfo() { return commands().getString("dice.info",
            "Использование: /dice [кол-во]"); }
    public String diceInfoMax() { return commands().getString("dice.info_max",
            "Максимальное количество бросков: [max]"); }
    public int diceMaxRolls() { return commands().getInt("dice.maxRolls", 10); }
    public List<String> diceResults() { return commands().getStringList("dice.results"); }
    public String diceFormat() { return commands().getString("dice.format",
            "Результат броска игрока <player>: <result>"); }
    public int diceRadius() { return commands().getInt("dice.radius", 32); }

    public String reloadInfo() { return commands().getString("reload.info", "<gray>Этот сервер использует самописную версию чата созданную ex-amess"); }
    public String reloadSuccess() { return commands().getString("reload.success", "<#339DD7> ℹ <#FFFDD0>Плагин успешно перезагружен"); }


    public boolean advancementMessagesEnabled() { return wfm().getBoolean("AdvancementListenerMessage.toggle", false); }
    public String advancementFormat() { return wfm().getString("AdvancementListenerMessage.format", "[\uD83C\uDFC6] <suffix><prefix><#B0CAE8><player> <reset>получил(-а) новое достижение <advancement>"); }
    public String advancementNickColor() {return wfm().getString("AdvancementListenerMessage.nickColor", "<#B0CAE8>");}
    public String advancementNameColor() {return wfm().getString("AdvancementListenerMessage.advancementNameColor", "<#B0CAE8>");}
    public String advancementTextColor() {return wfm().getString("AdvancementListenerMessage.advancementTextColor", "<#B0CAE8>");}

    public boolean deathMessagesEnabled() { return wfm().getBoolean("DeathListenerMessage.toggle", false); }
    public String deathFormat() { return wfm().getString("DeathListenerMessage.format", "[💀] <#B0CAE8><message>"); }
    public String victimDeathFormat() { return wfm().getString("DeathListenerMessage.victimFormat", "<suffix><prefix><#B0CAE8><player>"); }
    public String killerDeathFormat() { return wfm().getString("DeathListenerMessage.killerFormat", "<suffix><prefix><#B0CAE8><player>"); }
    public String victimNickColor() {return wfm().getString("DeathListenerMessage.victimNickColor", "<#B0CAE8>");}
    public String killerNickColor() {return wfm().getString("DeathListenerMessage.killerNickColor", "<#B0CAE8>");}


    public List<String> nicknameHoverLines() {
        List<String> lines = wfm().getStringList("NicknameComponent.hoverLines");
        if (lines.isEmpty()) {
            lines = List.of(
                    "<#339DD7>◆ <#FFFDD0>Информация об игроке",
                    "<dark_gray>┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈",
                    "<gray>⌂ Пинг: <#B0CAE8>%player_ping%<gray> мс",
                    "<gray>⏱ Наиграно: <#B0CAE8>%statistic_time_played%",
                    "",
                    "<#339DD7>✉ <#FFFDD0>Нажмите, чтобы написать в ЛС"
            );
        }
        return lines;
    }

    public String linkColor() { return wfm().getString("MessageParser.linkColor", "<#339DD7>"); }
    public boolean linkUnderline() { return wfm().getBoolean("MessageParser.linkUnderline", true); }
    public String linkHoverText() { return wfm().getString("MessageParser.linkHoverText", "<#339DD7>➤ <#FFFDD0>Открыть ссылку: <white><url>"); }


    public boolean playerKickEnabled() { return wfm().getBoolean("PlayerKick.toggle", true); }


    public String setSpawnSuccess() { return commands().getString("utils.setspawn.success",
            "Точка спавна была успешно установлена на ваше текущее местоположение"); }

    public String spawnLocationNotSet() { return commands().getString("utils.spawn.spawnNotSet",
            "Точка спавна не установлена"); }
    public String spawnSuccess() { return commands().getString("utils.spawn.tpSuccess",
            "Вы были телепортированы к точке спавна"); }
    public String getSpawnLocationRaw() { return commands().getString("utils.spawn.location", null); }
    public String spawnLocationReadError() { return commands().getString("utils.spawn.locationReadError",
            "Ошибка чтения точки спавна"); }
    public void setSpawnLocationRaw(String worldName, double x, double y, double z, float yaw, float pitch) {
        String value = worldName + ":" + x + "," + y + "," + z + "," + yaw + "," + pitch;
        commands().set("utils.spawn.location", value);
        ConfigManager.getInstance().save("commands.yml");
    }
}
