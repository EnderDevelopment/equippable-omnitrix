package com.enderdevelopment.plugin;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * The aliens the Omnitrix can transform into, each with its own effects.
 */
public final class AlienManager {

    /** One selectable alien transformation. */
    public record Alien(String name, PotionEffectType effect, int amplifier, String description) {
    }

    public static final List<Alien> ALIENS = List.of(
            new Alien("Heatblast", PotionEffectType.FIRE_RESISTANCE, 0, "Immune to fire"),
            new Alien("XLR8", PotionEffectType.SPEED, 2, "Extreme speed"),
            new Alien("Four Arms", PotionEffectType.STRENGTH, 1, "Super strength"),
            new Alien("Diamondhead", PotionEffectType.RESISTANCE, 1, "Tough body"),
            new Alien("Jump Load", PotionEffectType.JUMP_BOOST, 3, "Huge jumps"),
            new Alien("Grey Matter", PotionEffectType.NIGHT_VISION, 0, "See in the dark"),
            new Alien("Ripjaws", PotionEffectType.WATER_BREATHING, 0, "Breathe underwater"),
            new Alien("Wildvine", PotionEffectType.REGENERATION, 1, "Fast healing")
    );

    /** Finds an alien by name, or null when unknown. */
    public static Alien byName(String name) {
        for (Alien alien : ALIENS) {
            if (alien.name().equalsIgnoreCase(name)) {
                return alien;
            }
        }
        return null;
    }

    /** Returns the next alien in the cycle after the given one. */
    public static Alien next(String current) {
        int index = 0;
        for (int i = 0; i < ALIENS.size(); i++) {
            if (ALIENS.get(i).name().equalsIgnoreCase(current)) {
                index = i;
                break;
            }
        }
        return ALIENS.get((index + 1) % ALIENS.size());
    }

    /** The potion effect applied while the given alien is active. */
    public static PotionEffect effectFor(Alien alien) {
        return new PotionEffect(alien.effect(), 60, alien.amplifier(), true, false, true);
    }
}
