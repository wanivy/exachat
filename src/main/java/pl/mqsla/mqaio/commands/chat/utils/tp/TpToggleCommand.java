package pl.mqsla.mqaio.commands.chat.utils.tp;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;
import pl.mqsla.mqaio.managers.TpToggleManager;

public class TpToggleCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.tptoggleConsoleError()));
            return true;
        }

        TpToggleManager manager = TpToggleManager.getInstance();
        manager.toggle(player.getUniqueId());

        if (manager.isTpDisabled(player.getUniqueId())) {
            player.sendMessage(MM.deserialize(cfg.tptoggleDisabled()));
        } else {
            player.sendMessage(MM.deserialize(cfg.tptoggleEnabled()));
        }
        return true;
    }
}