package pl.mqsla.mqaio.commands.chat.sponsor;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;

public class HatCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.sponsorHatConsoleError()));
            return true;
        }

        if (!player.hasPermission("mqaio.sponsor.hat")) {
            player.sendMessage(MM.deserialize(cfg.sponsorHatNoPermission()));
            return true;
        }

        PlayerInventory inventory = player.getInventory();
        ItemStack itemInHand = inventory.getItemInMainHand();

        if (itemInHand.getType() == Material.AIR) {
            player.sendMessage(MM.deserialize(cfg.sponsorHatEmptyHand()));
            return true;
        }

        ItemStack currentHelmet = inventory.getHelmet();

        if (currentHelmet != null && currentHelmet.getType() != Material.AIR) {
            ItemMeta meta = currentHelmet.getItemMeta();
            if (meta != null && meta.hasEnchant(Enchantment.BINDING_CURSE)) {
                player.sendMessage(MM.deserialize(cfg.sponsorHatCurseBinding()));
                return true;
            }
        }

        inventory.setHelmet(itemInHand);
        inventory.setItemInMainHand(currentHelmet);

        player.sendMessage(MM.deserialize(cfg.sponsorHatSuccess()));

        return true;
    }
}