package gg.examess.chat.managers;

import org.bukkit.configuration.file.YamlConfiguration;
import gg.examess.chat.MainPaper;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class IgnoreManager {

    private static volatile IgnoreManager instance;
    private final Map<UUID, Set<UUID>> ignoreMap = new ConcurrentHashMap<>();
    private File dataFile;
    private YamlConfiguration data;

    private IgnoreManager() {}

    public static IgnoreManager getInstance() {
        return instance;
    }

    public static void init(MainPaper plugin) {
        IgnoreManager manager = new IgnoreManager();
        manager.load(plugin);
        instance = manager;
    }

    private void load(MainPaper plugin) {
        File dataDir = new File(plugin.getDataFolder(), "data");
        dataDir.mkdirs();
        dataFile = new File(dataDir, "ignore.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Не удалось создать ignore.yml: " + e.getMessage());
            }
        }
        data = YamlConfiguration.loadConfiguration(dataFile);

        for (String key : data.getKeys(false)) {
            UUID player;
            try {
                player = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            List<String> list = data.getStringList(key);
            Set<UUID> set = ConcurrentHashMap.newKeySet();
            for (String s : list) {
                try {
                    set.add(UUID.fromString(s));
                } catch (IllegalArgumentException ignored) {}
            }
            if (!set.isEmpty()) {
                ignoreMap.put(player, set);
            }
        }
    }

    private synchronized void save() {
        if (data == null || dataFile == null) return;
        for (Map.Entry<UUID, Set<UUID>> entry : ignoreMap.entrySet()) {
            List<String> list = new ArrayList<>();
            for (UUID uid : entry.getValue()) {
                list.add(uid.toString());
            }
            data.set(entry.getKey().toString(), list);
        }
        try {
            data.save(dataFile);
        } catch (IOException e) {
            MainPaper.plugin.getLogger().warning("Не удалось сохранить ignore.yml: " + e.getMessage());
        }
    }

    public void ignore(UUID player, UUID target) {
        ignoreMap.computeIfAbsent(player, k -> ConcurrentHashMap.newKeySet()).add(target);
        save();
    }

    public void unignore(UUID player, UUID target) {
        Set<UUID> set = ignoreMap.get(player);
        if (set != null) {
            set.remove(target);
            save();
        }
    }

    public boolean isIgnored(UUID player, UUID target) {
        Set<UUID> set = ignoreMap.get(player);
        return set != null && set.contains(target);
    }

    public Set<UUID> getIgnored(UUID player) {
        return Set.copyOf(ignoreMap.getOrDefault(player, Collections.emptySet()));
    }
}