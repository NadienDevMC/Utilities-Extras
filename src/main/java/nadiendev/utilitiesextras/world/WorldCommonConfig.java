package nadiendev.utilitiesextras.world;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Options needed while dimension registries load, before server configs exist. */
public final class WorldCommonConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DEEP_NETHER;
    public static final ModConfigSpec.BooleanValue DEEP_TWILIGHT_FOREST;
    public static final ModConfigSpec.BooleanValue TWILIGHT_DEEPSLATE;
    public static final ModConfigSpec.IntValue TWILIGHT_DEEPSLATE_TOP;
    public static final ModConfigSpec.BooleanValue TWILIGHT_BOTANIA_FLORA;

    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("depth");
        DEEP_NETHER = BUILDER.comment("The Nether goes down to Y -64. Applies when the world is loaded again. Old chunks keep their old floor.")
                .define("deepNether", true);
        DEEP_TWILIGHT_FOREST = BUILDER.comment("The Twilight Forest goes down to Y -64. Applies when the world is loaded again. Old chunks keep their old floor.")
                .define("deepTwilightForest", true);
        TWILIGHT_DEEPSLATE = BUILDER.comment("Deepslate in the new Twilight Forest layers (needs deepTwilightForest).")
                .define("twilightDeepslate", true);
        TWILIGHT_DEEPSLATE_TOP = BUILDER.comment("Y where deepslate starts; it blends in over the 8 blocks below. The Twilight surface is around Y 0.")
                .defineInRange("twilightDeepslateTop", -24, -48, 8);
        BUILDER.pop();

        BUILDER.push("botania");
        TWILIGHT_BOTANIA_FLORA = BUILDER.comment("Botania mystical flowers and mushrooms also generate in the Twilight Forest. Needs Botania and Twilight Forest. Applies when the world is loaded again.")
                .define("twilightBotaniaFlora", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private WorldCommonConfig() {
    }
}
