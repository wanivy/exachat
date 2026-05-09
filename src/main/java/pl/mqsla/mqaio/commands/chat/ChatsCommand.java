package pl.mqsla.mqaio.commands.chat;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.managers.ChatPreferencesManager;

import java.util.List;
import java.util.UUID;

public class ChatsCommand implements CommandExecutor, Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final String TITLE = "Настройки чатов";

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (!(sender instanceof Player player)) return true;
        openGui(player);
        return true;
    }

    private void openGui(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MM.deserialize("<dark_gray>Настройки чатов"));
        UUID uuid = player.getUniqueId();
        ChatPreferencesManager prefs = ChatPreferencesManager.getInstance();

        inv.setItem(11, buildItem(
                prefs.isGlobalEnabled(uuid) ? Material.LIME_DYE : Material.GRAY_DYE,
                "<italic:false><gold>Глобальный чат",
                prefs.isGlobalEnabled(uuid) ? "<italic:false><green>✔ Включён" : "<italic:false><red>✘ Выключен",
                "<italic:false><gray>Получение сообщений из глобального чата"
        ));

        inv.setItem(13, buildItem(
                prefs.isLocalEnabled(uuid) ? Material.LIME_DYE : Material.GRAY_DYE,
                "<italic:false><aqua>Локальный чат",
                prefs.isLocalEnabled(uuid) ? "<italic:false><green>✔ Включён" : "<italic:false><red>✘ Выключен",
                "<italic:false><gray>Получение сообщений из локального чата"
        ));

        inv.setItem(15, buildItem(
                prefs.isFilterEnabled(uuid) ? Material.LIME_DYE : Material.GRAY_DYE,
                "<italic:false><light_purple>Запретки",
                prefs.isFilterEnabled(uuid) ? "<italic:false><green>✔ Цензура включена" : "<italic:false><red>✘ Вижу оригинал",
                "<italic:false><gray>Запрещённые слова будут заменены на ***"
        ));

        player.openInventory(inv);
    }

    private ItemStack buildItem(Material material, String name, String status, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(MM.deserialize(name));
        meta.lore(List.of(
                MM.deserialize(status),
                MM.deserialize(lore),
                MM.deserialize("<italic:false><dark_gray>» Нажмите чтобы переключить")
        ));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getView().title().equals(MM.deserialize("<dark_gray>Настройки чатов"))) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            ChatPreferencesManager prefs = ChatPreferencesManager.getInstance();
            UUID uuid = player.getUniqueId();
            if (slot == 11) {
                prefs.toggleGlobal(uuid);
                openGui(player);
            } else if (slot == 13) {
                prefs.toggleLocal(uuid);
                openGui(player);
            } else if (slot == 15) {
                prefs.toggleFilter(uuid);
                openGui(player);
            }
        }
    }
}