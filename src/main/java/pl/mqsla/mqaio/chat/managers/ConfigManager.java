package pl.mqsla.mqaio.chat.managers;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import pl.mqsla.mqaio.chat.MainPaper;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private static ConfigManager instance;
    private final MainPaper plugin;

    private final Map<String, YamlConfiguration> configs = new HashMap<>();
    private final Map<String, File> files = new HashMap<>();

    private static final String[] CONFIG_FILES = {
            "chat.yml",
            "filter.yml",
            "discord.yml",
            "listeners.yml",
            "commands.yml",
            "magma.yml",
            "announcements.yml"
    };

    private ConfigManager(MainPaper plugin) {
        this.plugin = plugin;
    }

    public static ConfigManager getInstance() {
        return instance;
    }

    public static void init(MainPaper plugin) {
        instance = new ConfigManager(plugin);
        instance.loadAll();
    }

    private void loadAll() {
        for (String name : CONFIG_FILES) {
            loadConfig(name);
        }
    }

    private void loadConfig(String name) {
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

        configs.put(name, cfg);
        files.put(name, file);
    }

    public void reloadAll() {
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
            configs.put(name, cfg);
        }
    }

    public FileConfiguration get(String name) {
        return configs.get(name);
    }

    public void save(String name) {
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