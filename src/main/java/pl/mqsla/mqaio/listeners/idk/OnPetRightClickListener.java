package pl.mqsla.mqaio.listeners.idk;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.EntityEffect;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import pl.mqsla.mqaio.MainConfig;

public class OnPetRightClickListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @EventHandler
    public void onPlayerRightClickWithPet(PlayerInteractAtEntityEvent event) {
        MainConfig cfg = MainConfig.getInstance();
        if (!cfg.petRightClickEnabled()) return;
        if (!(event.getRightClicked() instanceof Player targetPlayer)) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        for (Entity nearby : player.getNearbyEntities(12.0, 12.0, 12.0)) {
            if (!(nearby instanceof Animals animal)) continue;
            if (!animal.isLeashed() || animal.getLeashHolder() != player) continue;
            if (!(animal instanceof Tameable pet) || pet.getOwner() != player) continue;

            pet.setOwner(targetPlayer);
            pet.setLeashHolder(targetPlayer);
            pet.playEffect(EntityEffect.WOLF_SHAKE);

            Component toPlayer = MM.deserialize(cfg.petTransferMessagePlayer(),
                    Placeholder.parsed("player", targetPlayer.getName()),
                    Placeholder.parsed("pex", pet.getName())
            );
            Component toTarget = MM.deserialize(cfg.petTransferMessageTarget(),
                    Placeholder.parsed("player", player.getName()),
                    Placeholder.parsed("pex", pet.getName())
            );

            player.sendActionBar(toPlayer);
            targetPlayer.sendActionBar(toTarget);
        }
    }
}
