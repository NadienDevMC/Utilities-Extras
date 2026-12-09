package nadiendev.utilitiesextras.map;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class MapServerConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ALLOW_CAVE_MAP;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ALLOW_CAVE_MAP = builder.comment("Whether players may use the cave layers of the map.")
                .define("allowCaveMap", true);
        SPEC = builder.build();
    }

    private MapServerConfig() {
    }

    /** Servers without this mod do not send the value, so it counts as allowed. */
    public static boolean caveMapAllowed() {
        return !SPEC.isLoaded() || ALLOW_CAVE_MAP.get();
    }
}
