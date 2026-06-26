package pl.mqsla.mqaio.chat.managers;

import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;

public class VanishManager {

    private static VanishManager instance;

    private VanishManager() {}

    public static VanishManager getInstance() {
        if (instance == null) instance = new VanishManager();
        return instance;
    }

    public boolean isVanished(Player player) {
        for (MetadataValue meta : player.getMetadata("vanished")) {
            if (meta.asBoolean()) return true;
        }
        return false;
    }
}