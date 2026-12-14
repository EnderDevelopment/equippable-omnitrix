package com.enderdevelopment.plugin;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.List;

/**
 * Creates and identifies the Omnitrix item.
 */
public final class OmnitrixItem {

    private final NamespacedKey key;
    private final NamespacedKey alienKey;

    public OmnitrixItem(Main plugin) {
        this.key = new NamespacedKey(plugin, "omnitrix");
        this.alienKey = new NamespacedKey(plugin, "omnitrix_alien");
    }

    /** True when the given item is an Omnitrix. */
    public boolean isOmnitrix(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return false;
        }
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    /** Reads the currently selected alien name, or null. */
    public String getAlien(ItemStack item) {
        if (!isOmnitrix(item)) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(alienKey, PersistentDataType.STRING);
    }

    /** Writes the currently selected alien name. */
    public void setAlien(ItemStack item, String alien) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(alienKey, PersistentDataType.STRING, alien);
        item.setItemMeta(meta);
    }

    /** Restyles the item to show its state (idle, active or recharging). */
    public void applyState(ItemStack item, String alien, State state) {
        ItemMeta meta = item.getItemMeta();
        Component name;
        NamedTextColor color;
        if (state == State.ACTIVE) {
            color = NamedTextColor.GREEN;
        } else if (state == State.RECHARGING) {
            color = NamedTextColor.RED;
        } else {
            color = NamedTextColor.GRAY;
        }
        if (state == State.ACTIVE) {
            name = Component.text("Omnitrix", color)
                    .append(Component.text(" [" + alien + "]", NamedTextColor.DARK_GREEN));
        } else {
            name = Component.text("Omnitrix", color);
        }
        meta.displayName(name);
        meta.setUnbreakable(true);
        meta.lore(List.of(
                Component.text("Right-click: transform / revert", NamedTextColor.DARK_GRAY),
                Component.text("Shift + right-click: cycle alien", NamedTextColor.DARK_GRAY),
                Component.text("State: " + state.name().toLowerCase(), NamedTextColor.DARK_GRAY)
        ));
        item.setItemMeta(meta);
    }

    /** Builds a fresh, inactive Omnitrix item. */
    public ItemStack create() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        applyState(item, AlienManager.ALIENS.get(0).name(), State.IDLE);
        return item;
    }

    public enum State {
        IDLE, ACTIVE, RECHARGING
    }
}
