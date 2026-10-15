package gg.examess.chat.managers;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import gg.examess.chat.MainPaper;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private static volatile ConfigManager instance;
    private final MainPaper plugin;

    private volatile Map<String, YamlConfiguration> configs = Map.of();
    private final Map<String, File> files = new HashMap<>();

    private static final String[] CONFIG_FILES = {
            "discord.yml",
            "listeners.yml",
            "messages.yml",
            "features.yml",
            "announcements.yml"
    };

    private ConfigManager(MainPaper plugin) {
        this.plugin = plugin;
    }

    public static ConfigManager getInstance() {
        return instance;
    }

    public static void init(MainPaper plugin) {
        ConfigManager manager = new ConfigManager(plugin);
        manager.loadAll();
        instance = manager;
    }

    private void loadAll() {
        Map<String, YamlConfiguration> loaded = new HashMap<>();
        for (String name : CONFIG_FILES) {
            loaded.put(name, loadConfig(name));
        }
        configs = Map.copyOf(loaded);
    }

    private YamlConfiguration loadConfig(String name) {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            InputStream resource = plugin.getResource(name);
            if (resource != null) {
                plugin.saveResource(name, false);
            } else {
                try {
                    file.getParentFile().mkdirs();
                    file.createNewFile();
                } catch (Exception e) {
                    plugin.getLogger().warning("Не удалось создать " + name + ": " + e.getMessage());
                }
            }
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);

        InputStream defaultStream = plugin.getResource(name);
        if (defaultStream != null) {
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defaultStream, StandardCharsets.UTF_8)
            );
            cfg.setDefaults(defaults);
            cfg.options().copyDefaults(true);
            try {
                cfg.save(file);
            } catch (Exception e) {
                plugin.getLogger().warning("Не удалось сохранить " + name + ": " + e.getMessage());
            }
        }

        files.put(name, file);
        return cfg;
    }

    public synchronized void reloadAll() {
        Map<String, YamlConfiguration> loaded = new HashMap<>(configs);
        for (String name : CONFIG_FILES) {
            File file = files.get(name);
            if (file == null) continue;
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            InputStream defaultStream = plugin.getResource(name);
            if (defaultStream != null) {
                YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defaultStream, StandardCharsets.UTF_8)
                );
                cfg.setDefaults(defaults);
                cfg.options().copyDefaults(true);
            }
            loaded.put(name, cfg);
        }
        configs = Map.copyOf(loaded);
    }

    public FileConfiguration get(String name) {
        return configs.get(name);
    }

    public synchronized void save(String name) {
        YamlConfiguration cfg = configs.get(name);
        File file = files.get(name);
        if (cfg == null || file == null) return;
        try {
            cfg.save(file);
        } catch (Exception e) {
            plugin.getLogger().warning("Не удалось сохранить " + name + ": " + e.getMessage());
        }
    }
}