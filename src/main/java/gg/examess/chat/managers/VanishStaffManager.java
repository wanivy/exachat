package gg.examess.chat.managers;

import gg.examess.chat.MainPaper;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

public class VanishStaffManager {

    private static VanishStaffManager instance;

    private final NamespacedKey vanishKey;
    private final NamespacedKey staffChatKey;

    private VanishStaffManager() {
        this.vanishKey = new NamespacedKey(MainPaper.plugin, "vanished");
        this.staffChatKey = new NamespacedKey(MainPaper.plugin, "staffchat");
    }

    public static VanishStaffManager getInstance() {
        if (instance == null) {
            instance = new VanishStaffManager();
        }
        return instance;
    }

    public boolean isVanished(Player player) {
        if (player == null) return false;

        return Boolean.TRUE.equals(player.getPersistentDataContainer().get(vanishKey, PersistentDataType.BOOLEAN));
    }

    public boolean isInStaffChat(Player player) {
        if (player == null) return false;

        return Boolean.TRUE.equals(player.getPersistentDataContainer().get(staffChatKey, PersistentDataType.BOOLEAN));
    }
}