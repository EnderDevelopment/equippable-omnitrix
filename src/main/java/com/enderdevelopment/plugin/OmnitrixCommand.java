package com.enderdevelopment.plugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * The /omnitrix command: gives the Omnitrix item.
 */
public final class OmnitrixCommand implements org.bukkit.command.CommandExecutor {

    private final OmnitrixItem item;

    public OmnitrixCommand(OmnitrixItem item) {
        this.item = item;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }
        if (!player.hasPermission("omnitrix.give")) {
            player.sendMessage(Component.text("You do not have permission to use the Omnitrix.", NamedTextColor.RED));
            return true;
        }
        ItemStack omnitrix = item.create();
        player.getInventory().addItem(omnitrix).values()
                .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        player.sendMessage(Component.text("You received the Omnitrix!", NamedTextColor.GOLD));
        return true;
    }
}
