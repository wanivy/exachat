package gg.examess.chat.managers.ext.apis;

import org.bukkit.entity.Player;

public class NickAPIOptional {

        private final boolean isAvailable;

        public NickAPIOptional() {
            this.isAvailable = checkNickAPIAvailable();
        }

        private boolean checkNickAPIAvailable() {
            try {
                Class.forName("pl.mqsla.mqaio.nick.api.NickAPIProvider");
                return true;
            } catch (ClassNotFoundException e) {
                return false;
            }
        }

        public String getNickOrName(Player player) {
            if (!isAvailable) {
                return player.getName();
            }

            try {
                Class<?> nickAPIProviderClass = Class.forName("pl.mqsla.mqaio.nick.api.NickAPIProvider");
                Object instance = nickAPIProviderClass.getField("INSTANCE").get(null);
                Object nickAPI = instance.getClass().getMethod("get").invoke(instance);

                if (nickAPI == null) {
                    return player.getName();
                }

                Object result = nickAPI.getClass().getMethod("getNickOrName", Player.class).invoke(nickAPI, player);
                return result != null ? result.toString() : player.getName();
            } catch (Exception e) {
                return player.getName();
            }
        }
}
