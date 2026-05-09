package pl.mqsla.mqaio.managers;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import pl.mqsla.mqaio.MainPaper;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TpToggleManager {

    private static TpToggleManager instance;

    private final Set<UUID> tpDisabled = ConcurrentHashMap.newKeySet();

    private File toggleFile;
    private YamlConfiguration toggleData;

    private File logoutFile;
    private YamlConfiguration logoutData;

    private TpToggleManager() {}

    public static TpToggleManager getInstance() {
        if (instance == null) instance = new TpToggleManager();
        return instance;
    }

    public static void init(MainPaper plugin) {
        instance = new TpToggleManager();
        instance.load(plugin);
    }

    private void load(MainPaper plugin) {
        File dataDir = new File(plugin.getDataFolder(), "data");
        dataDir.mkdirs();

        toggleFile = new File(dataDir, "tptoggle.yml");
        if (!toggleFile.exists()) {
            try { toggleFile.createNewFile(); } catch (IOException e) {
                plugin.getLogger().warning("Не удалось создать tptoggle.yml: " + e.getMessage());
            }
        }
        toggleData = YamlConfiguration.loadConfiguration(toggleFile);
        for (String key : toggleData.getKeys(false)) {
            try { tpDisabled.add(UUID.fromString(key)); } catch (IllegalArgumentException ignored) {}
        }

        logoutFile = new File(dataDir, "logout_locations.yml");
        if (!logoutFile.exists()) {
            try { logoutFile.createNewFile(); } catch (IOException e) {
                plugin.getLogger().warning("Не удалось создать logout_locations.yml: " + e.getMessage());
            }
        }
        logoutData = YamlConfiguration.loadConfiguration(logoutFile);
    }

    public boolean isTpDisabled(UUID uuid) {
        return tpDisabled.contains(uuid);
    }

    public void enable(UUID uuid) {
        tpDisabled.remove(uuid);
        toggleData.set(uuid.toString(), null);
        saveToggle();
    }

    public void disable(UUID uuid) {
        tpDisabled.add(uuid);
        toggleData.set(uuid.toString(), true);
        saveToggle();
    }

    public void toggle(UUID uuid) {
        if (isTpDisabled(uuid)) enable(uuid);
        else disable(uuid);
    }

    private void saveToggle() {
        try { toggleData.save(toggleFile); } catch (IOException e) {
            MainPaper.plugin.getLogger().warning("Не удалось сохранить tptoggle.yml: " + e.getMessage());
        }
    }

    public void saveLogoutLocation(UUID uuid, Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        String key = uuid.toString();
        logoutData.set(key + ".world", loc.getWorld().getName());
        logoutData.set(key + ".x", loc.getX());
        logoutData.set(key + ".y", loc.getY());
        logoutData.set(key + ".z", loc.getZ());
        logoutData.set(key + ".yaw", (double) loc.getYaw());
        logoutData.set(key + ".pitch", (double) loc.getPitch());
        try { logoutData.save(logoutFile); } catch (IOException e) {
            MainPaper.plugin.getLogger().warning("Не удалось сохранить logout_locations.yml: " + e.getMessage());
        }
    }

    public Location getLogoutLocation(UUID uuid) {
        String key = uuid.toString();
        if (!logoutData.contains(key)) return null;
        String worldName = logoutData.getString(key + ".world");
        if (worldName == null) return null;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        double x = logoutData.getDouble(key + ".x");
        double y = logoutData.getDouble(key + ".y");
        double z = logoutData.getDouble(key + ".z");
        float yaw = (float) logoutData.getDouble(key + ".yaw");
        float pitch = (float) logoutData.getDouble(key + ".pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }
}