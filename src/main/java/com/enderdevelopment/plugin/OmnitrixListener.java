package com.enderdevelopment.plugin;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * Handles right-clicks on the Omnitrix: transform, revert and cycle aliens.
 */
public final class OmnitrixListener implements Listener {

    private final OmnitrixItem item;
    private final TransformManager transforms;

    public OmnitrixListener(OmnitrixItem item, TransformManager transforms) {
        this.item = item;
        this.transforms = transforms;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack held = event.getItem();
        if (!item.isOmnitrix(held)) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();

        if (player.isSneaking()) {
            // Cycle to the next alien.
            if (transforms.isActive(player)) {
                player.sendActionBar(Component.text("Revert before switching alien!", NamedTextColor.RED));
                return;
            }
            AlienManager.Alien next = AlienManager.next(item.getAlien(held));
            item.setAlien(held, next.name());
            item.applyState(held, next.name(), OmnitrixItem.State.IDLE);
            player.sendActionBar(Component.text("Selected: " + next.name() + " (" + next.description() + ")",
                    NamedTextColor.AQUA));
            return;
        }

        if (transforms.isRecharging(player)) {
            player.sendActionBar(Component.text("Omnitrix recharging (" + transforms.rechargeSecondsLeft(player)
                    + "s left)", NamedTextColor.RED));
            return;
        }

        if (transforms.isActive(player)) {
            transforms.revert(player, held);
        } else {
            transforms.transform(player, held);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        transforms.clear(event.getPlayer());
    }
}
