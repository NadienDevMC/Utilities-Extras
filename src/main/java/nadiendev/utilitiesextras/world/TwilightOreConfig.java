package nadiendev.utilitiesextras.world;

import java.util.List;
import java.util.function.Supplier;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Mod ores in the Twilight Forest. Reloadable; a change only affects chunks generated afterwards. */
public final class TwilightOreConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue AUTOMATIC;
    public static final ModConfigSpec.DoubleValue COUNT_MULTIPLIER;
    public static final ModConfigSpec.IntValue MAX_Y;
    public static final ModConfigSpec.BooleanValue FOLD_HIGH_VEINS;
    public static final ModConfigSpec.BooleanValue DEEPSLATE_VARIANTS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BIOMES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PRIORITY;

    public static final ModConfigSpec SPEC;

    static {
        Supplier<String> newElement = () -> "";
        ENABLED = BUILDER.comment("Generate mod ores in the Twilight Forest.")
                .define("twilightOres", true);
        AUTOMATIC = BUILDER.comment("Also add the overworld ores of any other mod, one mod per material (c:ores/<material>).")
                .define("automaticModOres", true);
        COUNT_MULTIPLIER = BUILDER.comment("Vein amount multiplier. The floor at Y -64 spreads the veins over more layers; about 1.6 restores the old density.")
                .defineInRange("oreCountMultiplier", 1.0D, 0.0D, 16.0D);
        MAX_Y = BUILDER.comment("Highest Y of the veins. The Twilight Forest surface is much lower than the overworld one.")
                .defineInRange("oreMaxY", 20, -63, 319);
        FOLD_HIGH_VEINS = BUILDER.comment("Automatic ores declared above oreMaxY are moved down into the rock instead of being lost in the air.")
                .define("foldHighVeins", true);
        DEEPSLATE_VARIANTS = BUILDER.comment("Add the deepslate_ variant of an ore when its vein only targets stone.")
                .define("oreDeepslateVariants", true);
        BIOMES = BUILDER.comment("Biomes with mod ores: ids or #tags.")
                .defineListAllowEmpty("twilightOreBiomes",
                        List.of("#twilightforest:in_twilight_forest", "twilightforest:highlands_underground"),
                        newElement, value -> value instanceof String);
        BLACKLIST = BUILDER.comment("Never generated: mod ids, configured/placed feature ids, block ids or materials such as 'c:ores/tin'.")
                .defineListAllowEmpty("oreBlacklist", List.of(), newElement, value -> value instanceof String);
        PRIORITY = BUILDER.comment("Preferred mods when several add the same material, best first. The first one also replaces the built-in veins of other mods.")
                .defineListAllowEmpty("orePriority", List.of("alltheores", "mekanism", "create"),
                        newElement, value -> value instanceof String);
        SPEC = BUILDER.build();
    }

    private TwilightOreConfig() {
    }
}
