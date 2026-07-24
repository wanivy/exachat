package gg.examess.chat.managers.ext.apis;

import org.bukkit.entity.Player;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryOptions;

public class LuckPermsManager {
    private static LuckPermsManager instance;
    private final LuckPerms api;

    private LuckPermsManager() {
        this.api = LuckPermsProvider.get();
    }

    public static LuckPermsManager getInstance() {
        if (instance == null) {
            instance = new LuckPermsManager();
        }
        return instance;
    }

    private CachedMetaData getCachedMetaData(Player player) {
        User user = api.getPlayerAdapter(Player.class).getUser(player);
        return user.getCachedData().getMetaData(QueryOptions.defaultContextualOptions());
    }

    public String getPlayerPrefix(Player player) {
        String prefix = getCachedMetaData(player).getPrefix();
        return (prefix != null) ? prefix : "";
    }

    public String getPlayerSuffix(Player player) {
        String suffix = getCachedMetaData(player).getSuffix();
        return (suffix != null) ? suffix : "";
    }
}
