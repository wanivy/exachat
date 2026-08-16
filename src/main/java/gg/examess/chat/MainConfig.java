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

    private FileConfiguration discord() { return ConfigManager.getInstance().get("discord.yml"); }
    private FileConfiguration listeners() { return ConfigManager.getInstance().get("listeners.yml"); }
    private FileConfiguration messages() { return ConfigManager.getInstance().get("messages.yml"); }
    private FileConfiguration features() { return ConfigManager.getInstance().get("features.yml"); }
    private FileConfiguration announcements() { return ConfigManager.getInstance().get("announcements.yml"); }

    public String consoleError() { return messages().getString("debug.console.error",
            "<red> ⚠ <#FFFDD0>Эта команда доступна только игрокам!"); }
    public String reloadInfo() { return messages().getString("debug.reload.info",
            "<gray>Этот сервер использует самописную версию чата созданную ex-amess"); }
    public String reloadSuccess() { return messages().getString("debug.reload.success",
            "<#339DD7> ℹ <#FFFDD0>Плагин успешно перезагружен"); }

    public String joinMessageReturning() { return listeners().getString("join.format.hasPlayedBefore",
            "[+] <player>"); }
    public String joinMessageFirstTime() { return listeners().getString("join.format.firstTime",
            "[+] <player> присоединился(-ась впервые!"); }
    public String quitMessage() { return listeners().getString("quit.format",
            "[-] <player>"); }

    public boolean autoSpawnEnabled() { return listeners().getBoolean("utils.spawn.autoSpawn", false); }

    public String chatFormatGlobal() { return listeners().getString("chat.global.format",
            "[!] <suffix><prefix> <player> > <message>"); }
    public boolean chatGlobalEnabled() { return listeners().getBoolean("chat.global.toggle", true); }
    public String chatFormatLocal() { return listeners().getString("chat.local.format",
            "<suffix><prefix> <player> > <message>"); }
    public boolean chatLocalEnabled() { return listeners().getBoolean("chat.local.toggle", true); }
    public double chatLocalRadius() { return listeners().getDouble("chat.local.radius", 100); }
    public String chatFormatWhisper() { return listeners().getString("chat.whisper.format",
            "[*] <suffix><prefix> <player> > <message>"); }
    public boolean chatWhisperEnabled() { return listeners().getBoolean("chat.whisper.toggle", true); }
    public String chatWhisperDisabled() { return listeners().getString("chat.whisper.disabled",
            "<red> ⚠ <#FFFDD0>Чат шепотом отключен!"); }
    public double chatWhisperRadius() { return listeners().getDouble("chat.whisper.radius", 50); }
    public String chatLengthError() { return listeners().getString("chat.lengthError",
            "<red> ⚠ <#FFFDD0>Сообщение слишком короткое!"); }
    public String chatDisabled() {return listeners().getString("chat.disabledGlobal",
            "<red> ⚠ <#FFFDD0>Чат сейчас недоступен!");}


    public boolean titleReturningEnabled() { return listeners().getBoolean("join.title.hasPlayedBefore.toggle", false); }
    public boolean titleFirstTimeEnabled() { return listeners().getBoolean("join.title.firstTime.toggle", false); }

    public String titleReturningMain() { return listeners().getString("join.title.hasPlayedBefore.title",
            "<#FFFFFF>С возвращением, <#FF9B00><player>"); }
    public String titleReturningSubtitle() { return listeners().getString("join.title.hasPlayedBefore.subtitle",
            "<gray>Приятной игры!"); }
    public String titleFirstTimeMain() { return listeners().getString("join.title.firstTime.title",
            "<#FFFFFF>Добро пожаловать, <#FF9B00><player>"); }
    public String titleFirstTimeSubtitle() { return listeners().getString("join.title.firstTime.subtitle",
            "<gray>Приятной игры!"); }

    public int titleFadeIn() { return listeners().getInt("join.title.fadeIn", 1); }
    public int titleStay() { return listeners().getInt("join.title.stay", 5); }
    public int titleFadeOut() { return listeners().getInt("join.title.fadeOut", 1); }

    public boolean newsLineEnabled() { return listeners().getBoolean("join.newsline.toggle", false); }
    public long newsLineDelayTicks() { return listeners().getLong("join.newsline.delayTicks", 40); }
    public List<String> newsLineMessages() { return listeners().getStringList("join.newsline.format"); }

    public boolean tutorialEnabled() { return listeners().getBoolean("join.tutorial.toggle", false); }
    public List<String> tutorialLines() { return listeners().getStringList("join.tutorial.format"); }

    public boolean soundFirstTimeEnabled() { return listeners().getBoolean("join.sound.firstTime.toggle", false); }
    public String soundFirstTime() { return listeners().getString("join.sound.firstTime.playSound", "entity.player.levelup"); }
    public boolean soundReturningEnabled() { return listeners().getBoolean("join.sound.hasPlayedBefore.toggle", false); }
    public String soundReturning() { return listeners().getString("join.sound.hasPlayedBefore.playSound", "entity.villager.yes"); }
    public float soundVolume() { return (float) listeners().getDouble("join.sound.volume", 1.0); }
    public float soundPitch() { return (float) listeners().getDouble("join.sound.pitch", 1.0); }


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

    public boolean discordEnabled() { return discord().getBoolean("discord.enabled", false); }
    public String discordGlobalChannel() { return discord().getString("discord.global-channel", "global"); }
    public String discordLocalChannel() { return discord().getString("discord.local-channel", "local"); }
    public String discordWhisperChannel() { return discord().getString("discord.whisper-channel", "whisper"); }


    public String msgFormatTarget() { return messages().getString("chat.msg.target",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgFormatPlayer() { return messages().getString("chat.msg.player",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgSoundSent() { return messages().getString("chat.msg.sound.sent.play",
            "entity.experience_orb.pickup"); }
    public String msgSoundReceive() { return messages().getString("chat.msg.sound.receive.play",
            "entity.experience_orb.pickup"); }
    public float msgSoundVolume() { return (float) messages().getDouble("chat.msg.sound.volume", 1.0); }
    public float msgSoundPitch() { return (float) messages().getDouble("chat.msg.sound.pitch", 1.0); }
    public boolean msgSoundSentEnabled() { return messages().getBoolean("chat.msg.sound.sent.toggle", false); }
    public boolean msgSoundReceiveEnabled() { return messages().getBoolean("chat.msg.sound.receive.toggle", true); }
    public String msgInfo() { return messages().getString("chat.msg.info",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgTargetOffline() { return messages().getString("chat.msg.targetOffline",
            "<#8B0000><player> <gray>→ <#CD5C5C><target><gray>: <#5454fc><reset><message>"); }
    public String msgTargetIsYou() { return messages().getString("chat.msg.targetIsYou", ""); }
    public String replyInfo() { return messages().getString("chat.reply.info",
            "Использование: /reply <сообщение>"); }
    public String replyNoTarget() { return messages().getString("chat.reply.noTarget",
            "Вам некому отвечать"); }
    public String ignoreSelf() { return messages().getString("chat.ignore.self",
            "Вы не можете игнорировать самих себя"); }
    public String ignoreNotFound() { return messages().getString("chat.ignore.notFound",
            "Игрок <player> не найден"); }
    public String ignoreAdded() { return messages().getString("chat.ignore.added",
            "Игрок <player> добавлен в список игнорируемых"); }
    public String ignoreRemoved() { return messages().getString("chat.ignore.removed",
            "Игрок <player> удален из списка игнорируемых"); }
    public String ignoreListEmpty() { return messages().getString("chat.ignore.listEmpty",
            "Список игнорируемых пуст"); }
    public String ignoreListHeader() { return messages().getString("chat.ignore.listHeader",
            "Игнорируемые игроки:"); }
    public String ignoreListEntry() { return messages().getString("chat.ignore.listEntry",
            "<player>"); }
    public String ignoreBlockedSender() { return messages().getString("chat.ignore.blockedSender",
            "Игрок <player> не принимает от вас сообщения"); }
    public String ignoreBlockedTarget() { return messages().getString("chat.ignore.blockedTarget",
            "Вы игнорируете игрока <player>"); }
    public String ignoredMessageHint() {
        return messages().getString("chat.ignore.ignoredMessageHint",
                "<dark_gray>[<gray>Сообщение от игнорируемого игрока <gold><player><gray>] <dark_gray>(наведите для просмотра)");
    }


    public String doInfo() { return messages().getString("rp.do.info",
            "Использование: /do [команда]"); }
    public String doFormat() { return messages().getString("rp.do.format",
            "<player> > <action>:"); }
    public int doRadius() { return messages().getInt("rp.do.radius", 50); }
    public String tryInfo() { return messages().getString("rp.try.info",
            "Использование: /try [команда]"); }
    public String tryFormat() { return messages().getString("rp.try.format",
            "<player> > <action>:"); }
    public List<String> tryResults() {
        List<String> raw = messages().getStringList("rp.try.results");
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
    public int tryRadius() { return messages().getInt("rp.try.radius", 32); }

     public String diceInfo() { return messages().getString("rp.dice.info",
            "Использование: /dice [кол-во]"); }
    public String diceInfoMax() { return messages().getString("rp.dice.info_max",
            "Максимальное количество бросков: [max]"); }
    public int diceMaxRolls() { return messages().getInt("rp.dice.maxRolls", 10); }
    public List<String> diceResults() { return messages().getStringList("rp.dice.results"); }
    public String diceFormat() { return messages().getString("rp.dice.format",
            "Результат броска игрока <player>: <result>"); }
    public int diceRadius() { return messages().getInt("rp.dice.radius", 32); }


    public String setSpawnSuccess() { return messages().getString("utils.setspawn.success",
            "Точка спавна была успешно установлена на ваше текущее местоположение"); }

    public String spawnLocationNotSet() { return messages().getString("utils.spawn.spawnNotSet",
            "Точка спавна не установлена"); }
    public String spawnSuccess() { return messages().getString("utils.spawn.tpSuccess",
            "Вы были телепортированы к точке спавна"); }
    public String getSpawnLocationRaw() { return messages().getString("utils.spawn.location", null); }
    public String spawnLocationReadError() { return messages().getString("utils.spawn.locationReadError",
            "Ошибка чтения точки спавна"); }
    public void setSpawnLocationRaw(String worldName, double x, double y, double z, float yaw, float pitch) {
        String value = worldName + ":" + x + "," + y + "," + z + "," + yaw + "," + pitch;
        messages().set("utils.spawn.location", value);
        ConfigManager.getInstance().save("messages.yml");
    }


    public boolean advancementMessagesEnabled() { return features().getBoolean("features.advancementMessage.toggle", false); }
    public String advancementFormat() { return features().getString("features.advancementMessage.format", "[\uD83C\uDFC6] <suffix><prefix><#B0CAE8><player> <reset>получил(-а) новое достижение <advancement>"); }
    public String advancementNickColor() {return features().getString("features.advancementMessage.nickColor", "<#B0CAE8>");}
    public String advancementNameColor() {return features().getString("features.advancementMessage.advancementNameColor", "<#B0CAE8>");}
    public String advancementTextColor() {return features().getString("features.advancementMessage.advancementTextColor", "<#B0CAE8>");}

    public boolean deathMessagesEnabled() { return features().getBoolean("features.deathMessage.toggle", false); }
    public String deathFormat() { return features().getString("features.deathMessage.format", "[💀] <#B0CAE8><message>"); }
    public String victimDeathFormat() { return features().getString("features.deathMessage.victimFormat", "<suffix><prefix><#B0CAE8><player>"); }
    public String killerDeathFormat() { return features().getString("features.deathMessage.killerFormat", "<suffix><prefix><#B0CAE8><player>"); }
    public String victimNickColor() {return features().getString("features.deathMessage.victimNickColor", "<#B0CAE8>");}
    public String killerNickColor() {return features().getString("features.deathMessage.killerNickColor", "<#B0CAE8>");}

    public List<String> nicknameHoverLines() {
        List<String> lines = features().getStringList("features.nicknameComponent.hoverLines");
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

    public String linkColor() { return features().getString("features.linkParser.linkColor", "<#339DD7>"); }
    public boolean linkUnderline() { return features().getBoolean("features.linkParser.linkUnderline", true); }
    public String linkHoverText() { return features().getString("features.linkParser.linkHoverText", "<#339DD7>➤ <#FFFDD0>Открыть ссылку: <white><url>"); }

    public String mentionColor() { return features().getString("features.highlightMentions.mentionColor", "<gold>"); }
    public boolean mentionSoundEnabled() { return features().getBoolean("features.highlightMentions.mentionSound.toggle", true); }
    public String mentionSound() { return features().getString("features.highlightMentions.mentionSound.play", "entity.experience_orb.pickup"); }
    public float mentionSoundVolume() { return (float) features().getDouble("features.highlightMentions.mentionSound.volume", 1.0); }
    public float mentionSoundPitch() { return (float) features().getDouble("features.highlightMentions.mentionSound.pitch", 1.0); }


    public boolean playerKickEnabled() { return features().getBoolean("noPlayerSpamKick.toggle", true); }
}
