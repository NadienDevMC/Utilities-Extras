package nadiendev.utilitiesextras.map;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class MapClientConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<CaveMode> CAVE_MODE;
    public static final ModConfigSpec.IntValue LAYER_HEIGHT;
    public static final ModConfigSpec.IntValue SCAN_RADIUS;
    public static final ModConfigSpec.IntValue CHUNKS_PER_TICK;
    public static final ModConfigSpec.BooleanValue LIGHT_SHADING;
    public static final ModConfigSpec.BooleanValue ENTITIES_FOLLOW_LAYER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        CAVE_MODE = builder.comment("Cave layers on the FTB Chunks minimap and large map: OFF, AUTO (only underground) or ALWAYS.")
                .defineEnum("caveMode", CaveMode.AUTO);
        LAYER_HEIGHT = builder.comment("Height in blocks of each cave layer.")
                .defineInRange("layerHeight", 8, 4, 32);
        SCAN_RADIUS = builder.comment("Radius in chunks around the player that the cave map reads.")
                .defineInRange("scanRadius", 8, 2, 16);
        CHUNKS_PER_TICK = builder.comment("Chunks read per tick by the cave map.")
                .defineInRange("chunksPerTick", 4, 1, 16);
        LIGHT_SHADING = builder.comment("Brighten lit places on the cave map.")
                .define("lightShading", true);
        ENTITIES_FOLLOW_LAYER = builder.comment("While the cave map is shown, only show the icons of entities in the same layer.")
                .define("entitiesFollowLayer", true);
        SPEC = builder.build();
    }

    private MapClientConfig() {
    }
}
