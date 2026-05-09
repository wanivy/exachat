package pl.mqsla.mqaio.managers;

import org.bukkit.configuration.file.YamlConfiguration;
import pl.mqsla.mqaio.MainPaper;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatPreferencesManager {

    private static ChatPreferencesManager instance;

    private final ConcurrentHashMap<UUID, Boolean> globalEnabled = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Boolean> localEnabled = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Boolean> filterEnabled = new ConcurrentHashMap<>();

    private File dataFile;
    private YamlConfiguration data;

    private ChatPreferencesManager() {}

    public static ChatPreferencesManager getInstance() {
        if (instance == null) instance = new ChatPreferencesManager();
        return instance;
    }

    public static void init(MainPaper plugin) {
        instance = new ChatPreferencesManager();
        instance.load(plugin);
    }

    private void load(MainPaper plugin) {
        File dataDir = new File(plugin.getDataFolder(), "data");
        dataDir.mkdirs();
        dataFile = new File(dataDir, "chat_prefs.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Не удалось создать chat_prefs.yml: " + e.getMessage());
            }
        }
        data = YamlConfiguration.loadConfiguration(dataFile);
        for (String key : data.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            globalEnabled.put(uuid, data.getBoolean(key + ".global", true));
            localEnabled.put(uuid, data.getBoolean(key + ".local", true));
            filterEnabled.put(uuid, data.getBoolean(key + ".filter", true));
        }
    }

    private void savePlayer(UUID uuid) {
        if (data == null || dataFile == null) return;
        String k = uuid.toString();
        data.set(k + ".global", globalEnabled.getOrDefault(uuid, true));
        data.set(k + ".local", localEnabled.getOrDefault(uuid, true));
        data.set(k + ".filter", filterEnabled.getOrDefault(uuid, true));
        try {
            data.save(dataFile);
        } catch (IOException e) {
            MainPaper.plugin.getLogger().warning("Не удалось сохранить chat_prefs.yml: " + e.getMessage());
        }
    }

    public boolean isGlobalEnabled(UUID uuid) {
        return globalEnabled.getOrDefault(uuid, true);
    }

    public boolean isLocalEnabled(UUID uuid) {
        return localEnabled.getOrDefault(uuid, true);
    }

    public boolean isFilterEnabled(UUID uuid) {
        return filterEnabled.getOrDefault(uuid, true);
    }

    public void toggleGlobal(UUID uuid) {
        ensureLoaded(uuid);
        globalEnabled.put(uuid, !isGlobalEnabled(uuid));
        savePlayer(uuid);
    }

    public void toggleLocal(UUID uuid) {
        ensureLoaded(uuid);
        localEnabled.put(uuid, !isLocalEnabled(uuid));
        savePlayer(uuid);
    }

    public void toggleFilter(UUID uuid) {
        ensureLoaded(uuid);
        filterEnabled.put(uuid, !isFilterEnabled(uuid));
        savePlayer(uuid);
    }

    private void ensureLoaded(UUID uuid) {
        globalEnabled.putIfAbsent(uuid, true);
        localEnabled.putIfAbsent(uuid, true);
        filterEnabled.putIfAbsent(uuid, true);
    }
}