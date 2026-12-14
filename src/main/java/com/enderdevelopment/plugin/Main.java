package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Omnitrix plugin main class.
 */
public final class Main extends JavaPlugin {

    private OmnitrixItem item;
    private TransformManager transforms;
    private BukkitTask effectTask;

    @Override
    public void onEnable() {
        item = new OmnitrixItem(this);
        transforms = new TransformManager(item);

        OmnitrixCommand command = new OmnitrixCommand(item);
        if (getCommand("omnitrix") != null) {
            getCommand("omnitrix").setExecutor(command);
        }

        Bukkit.getPluginManager().registerEvents(new OmnitrixListener(item, transforms), this);

        // Refresh active effects and handle timeout / recharge every second.
        effectTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                for (ItemStack content : player.getInventory().getContents()) {
                    if (item.isOmnitrix(content)) {
                        transforms.tick(player, content);
                        break;
                    }
                }
            }
        }, 20L, 20L);

        getLogger().info("Omnitrix enabled. Use /omnitrix to get one.");
    }

    @Override
    public void onDisable() {
        if (effectTask != null) {
            effectTask.cancel();
        }
    }
}
