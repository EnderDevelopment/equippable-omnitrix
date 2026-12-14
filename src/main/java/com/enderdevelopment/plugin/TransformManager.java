package com.enderdevelopment.plugin;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks which players have the Omnitrix active and handles transformations,
 * effects and the recharge timer.
 */
public final class TransformManager {

    /** How long a transformation lasts, in milliseconds. */
    private static final long ACTIVE_MS = 60_000L;
    /** How long the recharge after a transformation lasts, in milliseconds. */
    private static final long RECHARGE_MS = 15_000L;

    private final OmnitrixItem item;
    private final Map<UUID, Long> activeUntil = new HashMap<>();
    private final Map<UUID, Long> rechargeUntil = new HashMap<>();

    public TransformManager(OmnitrixItem item) {
        this.item = item;
    }

    /** True while the player's Omnitrix is transformed. */
    public boolean isActive(Player player) {
        Long until = activeUntil.get(player.getUniqueId());
        return until != null && System.currentTimeMillis() < until;
    }

    /** True while the player's Omnitrix is recharging. */
    public boolean isRecharging(Player player) {
        Long until = rechargeUntil.get(player.getUniqueId());
        return until != null && System.currentTimeMillis() < until;
    }

    /** Seconds left of recharge, rounded up. */
    public long rechargeSecondsLeft(Player player) {
        Long until = rechargeUntil.get(player.getUniqueId());
        if (until == null) {
            return 0;
        }
        return Math.max(1, (until - System.currentTimeMillis() + 999) / 1000);
    }

    /** Transforms the Omnitrix held by the player into its selected alien. */
    public void transform(Player player, ItemStack omnitrix) {
        String alienName = item.getAlien(omnitrix);
        AlienManager.Alien alien = AlienManager.byName(alienName);
        if (alien == null) {
            alien = AlienManager.ALIENS.get(0);
            item.setAlien(omnitrix, alien.name());
        }
        activeUntil.put(player.getUniqueId(), System.currentTimeMillis() + ACTIVE_MS);
        rechargeUntil.remove(player.getUniqueId());
        item.applyState(omnitrix, alien.name(), OmnitrixItem.State.ACTIVE);
        player.sendActionBar(Component.text("Omnitrix: " + alien.name() + "!", NamedTextColor.GREEN));
    }

    /** Reverts the player back to human form. */
    public void revert(Player player, ItemStack omnitrix) {
        activeUntil.remove(player.getUniqueId());
        rechargeUntil.put(player.getUniqueId(), System.currentTimeMillis() + RECHARGE_MS);
        String alienName = item.getAlien(omnitrix);
        item.applyState(omnitrix, alienName == null ? AlienManager.ALIENS.get(0).name() : alienName,
                OmnitrixItem.State.RECHARGING);
        for (PotionEffect effect : player.getActivePotionEffects()) {
            if (effect.isAmbient() && effect.getDuration() <= 100) {
                player.removePotionEffect(effect.getType());
            }
        }
        player.sendActionBar(Component.text("Omnitrix recharging...", NamedTextColor.RED));
    }

    /** Called regularly: refreshes effects, handles timeouts and recharge finish. */
    public void tick(Player player, ItemStack omnitrix) {
        if (isActive(player)) {
            if (System.currentTimeMillis() >= activeUntil.get(player.getUniqueId())) {
                revert(player, omnitrix);
                return;
            }
            String alienName = item.getAlien(omnitrix);
            AlienManager.Alien alien = AlienManager.byName(alienName);
            if (alien != null) {
                player.addPotionEffect(AlienManager.effectFor(alien));
            }
        } else if (isRecharging(player) && System.currentTimeMillis() >= rechargeUntil.get(player.getUniqueId())) {
            rechargeUntil.remove(player.getUniqueId());
            String alienName = item.getAlien(omnitrix);
            item.applyState(omnitrix, alienName == null ? AlienManager.ALIENS.get(0).name() : alienName,
                    OmnitrixItem.State.IDLE);
            player.sendActionBar(Component.text("Omnitrix recharged!", NamedTextColor.GOLD));
        }
    }

    /** Clears state for a player that left the server. */
    public void clear(Player player) {
        activeUntil.remove(player.getUniqueId());
        rechargeUntil.remove(player.getUniqueId());
    }
}
