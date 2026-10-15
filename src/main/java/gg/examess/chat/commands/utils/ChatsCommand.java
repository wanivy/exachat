package gg.examess.chat.commands.utils;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.examess.chat.Scheduler;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import gg.examess.chat.managers.ChatPreferencesManager;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public class ChatsCommand implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("chats")
                .executes(ctx -> {
                    if (ctx.getSource().getSender() instanceof Player player) {
                        Scheduler.runEntity(player, () -> openGui(player));
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .build();
    }

    private void openGui(Player player) {
        MenuHolder holder = new MenuHolder(0);
        Inventory inv = Bukkit.createInventory(holder, 27, MM.deserialize("<dark_gray>Настройки чатов"));
        holder.inventory = inv;
        UUID uuid = player.getUniqueId();
        ChatPreferencesManager prefs = ChatPreferencesManager.getInstance();

        inv.setItem(11, buildItem(
                prefs.isGlobalEnabled(uuid) ? Material.LIME_DYE : Material.GRAY_DYE,
                "<!i><gold>Глобальный чат",
                prefs.isGlobalEnabled(uuid) ? "<!i><green>✔ Включён" : "<!i><red>✘ Выключен",
                "<!i><gray>Получение сообщений из глобального чата"
        ));

        inv.setItem(15, buildItem(
                prefs.isLocalEnabled(uuid) ? Material.LIME_DYE : Material.GRAY_DYE,
                "<!i><aqua>Локальный чат",
                prefs.isLocalEnabled(uuid) ? "<!i><green>✔ Включён" : "<!i><red>✘ Выключен",
                "<!i><gray>Получение сообщений из локального чата"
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
                MM.deserialize("<!i><dark_gray>» Нажмите чтобы переключить")
        ));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        // бро смотри оно теперь проверяет не по названию а по айдишнику
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) {
            return;
        }
        if (!(holder.getMenuId() == 0)){
            return;
        }

        event.setCancelled(true);

        ChatPreferencesManager prefs = ChatPreferencesManager.getInstance();
        UUID uuid = player.getUniqueId();

        int slot = event.getRawSlot();
        if (slot == 11) {
            prefs.toggleGlobal(uuid);
            refreshGui(player, holder);
        } else if (slot == 15) {
            prefs.toggleLocal(uuid);
            refreshGui(player, holder);
        }
    }

    private void refreshGui(Player player, MenuHolder holder) {
        Scheduler.runEntity(player, () -> {
            if (player.getOpenInventory().getTopInventory().getHolder() == holder) {
                openGui(player);
            }
        });
    }

    private static class MenuHolder implements InventoryHolder {

        private final int menuId;
        private Inventory inventory;

        private MenuHolder(int menuId) {
            this.menuId = menuId;
        }

        private int getMenuId() {
            return menuId;
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }
}
