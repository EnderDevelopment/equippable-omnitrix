# EquippableOmnitrix - Minecraft Plugin

EquippableOmnitrix is a Minecraft server plugin that adds a working, equipable and unequipable Omnitrix item to the game. Players receive a Nether Star-based Omnitrix, cycle through eight alien forms, transform to gain the matching potion effect, and revert either manually or automatically when the transformation times out, followed by a recharge cooldown. The item is identified with persistent data, changes its appearance based on its state (idle, active, recharging), and works out of the box on Paper/Spigot servers running Minecraft 1.21.

## Install

1. Build the plugin with Maven (`mvn package`) or download the ready-made JAR.
2. Copy the resulting JAR into your server's `plugins` folder.
3. Restart the server. The plugin requires Minecraft 1.21 (or newer 1.21.x) with Paper or Spigot.
4. The plugin registers the `/omnitrix` command and the `omnitrix.give` permission (default: server operators).

## Use

1. As a player with the `omnitrix.give` permission, run `/omnitrix` to receive the Omnitrix item.
2. Hold the Omnitrix in your main hand.
3. Shift + right-click to cycle to the next alien. The action bar shows the selected alien and its ability:
   - Heatblast: fire resistance
   - XLR8: extreme speed
   - Four Arms: super strength
   - Diamondhead: resistance
   - Jump Load: huge jumps
   - Grey Matter: night vision
   - Ripjaws: water breathing
   - Wildvine: fast regeneration
4. Right-click to transform. You gain the selected alien's potion effect for 60 seconds, and the item name turns green with the active alien shown.
5. Right-click again before the timer ends to revert early. The Omnitrix enters a 15-second recharge (red state) and tells you how many seconds remain if you try to transform during it.
6. When the transformation expires or the recharge finishes, the plugin notifies you via the action bar and restores the idle state automatically.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/52f14475-b444-4399-aa7c-a852133a8c6c?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=52f14475-b444-4399-aa7c-a852133a8c6c
