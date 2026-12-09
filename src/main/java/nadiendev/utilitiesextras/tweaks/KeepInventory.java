package nadiendev.utilitiesextras.tweaks;

import net.minecraft.world.level.Level;

/** Keep inventory por dimensión: la config manda y, si no nombra la dimensión, la gamerule. */
public final class KeepInventory {

    private KeepInventory() {
    }

    public static boolean applies(Level level, boolean gamerule) {
        if (!TweaksConfig.SPEC.isLoaded()) {
            return gamerule;
        }
        String dimension = level.dimension().location().toString();
        for (String entry : TweaksConfig.KEEP_INVENTORY_DIMENSIONS.get()) {
            String[] parts = entry.split(";", 2);
            if (parts[0].trim().equals(dimension)) {
                return parts.length < 2 || !parts[1].trim().equalsIgnoreCase("false");
            }
        }
        return gamerule;
    }
}
