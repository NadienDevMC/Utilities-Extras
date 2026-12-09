package nadiendev.utilitiesextras.content;

import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

/** Qué bloques puede acelerar la Temporal Bottle según sus etiquetas. */
public final class TimeBottleRules {

    private TimeBottleRules() {
    }

    public static boolean allows(BlockState state) {
        if (state.is(ContentTags.TEMPORAL_BLACKLIST)) {
            return false;
        }
        // Una whitelist vacía no restringe nada.
        return state.is(ContentTags.TEMPORAL_WHITELIST) || BuiltInRegistries.BLOCK
                .getTag(ContentTags.TEMPORAL_WHITELIST).map(tag -> tag.size() == 0).orElse(true);
    }
}
