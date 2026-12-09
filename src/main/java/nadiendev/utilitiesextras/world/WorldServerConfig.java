package nadiendev.utilitiesextras.world;

import java.util.List;
import java.util.function.Supplier;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Gameplay options, synced to clients. Read them live, never copy them into static fields. */
public final class WorldServerConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue TWILIGHT_STRUCTURES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> TWILIGHT_BIOMES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> TWILIGHT_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> TWILIGHT_EXCLUDED_SOURCE_BIOMES;
    public static final ModConfigSpec.IntValue TWILIGHT_LANDMARK_MARGIN;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DIMENSION_RULES;
    public static final ModConfigSpec.BooleanValue DISABLE_RUINED_PORTALS;
    public static final ModConfigSpec.BooleanValue TWILIGHT_ANCIENT_CITY;
    public static final ModConfigSpec.BooleanValue BURY_UNDERGROUND_STRUCTURES;
    public static final ModConfigSpec.BooleanValue METEORITE_LAKE_FIX;
    public static final ModConfigSpec.BooleanValue ANVIL_DISENCHANTING;
    public static final ModConfigSpec.BooleanValue CRYING_OBSIDIAN_PORTALS;
    public static final ModConfigSpec.BooleanValue PERSISTENT_NETHER_PORTALS;
    public static final ModConfigSpec.BooleanValue END_FRAME_PORTALS;
    public static final ModConfigSpec.IntValue END_FRAME_PORTAL_EYES;
    public static final ModConfigSpec.BooleanValue NETHER_PORTAL_LINK_FIX;
    public static final ModConfigSpec.BooleanValue END_PORTAL_LINK_FIX;
    public static final ModConfigSpec.BooleanValue NETHER_PORTALS_EVERYWHERE;
    public static final ModConfigSpec.BooleanValue END_PORTALS_EVERYWHERE;
    public static final ModConfigSpec.BooleanValue BEDS_IN_ALL_DIMENSIONS;
    public static final ModConfigSpec.BooleanValue WATER_IN_ALL_DIMENSIONS;
    public static final ModConfigSpec.BooleanValue DRAGON_EGG_EVERY_KILL;
    public static final ModConfigSpec.BooleanValue WITHER_ESCAPES_UNBREAKABLE;
    public static final ModConfigSpec.DoubleValue TWILIGHT_EXTRA_BIOME_CHANCE;
    public static final ModConfigSpec.IntValue TWILIGHT_EXTRA_BIOME_SIZE;

    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("structures");
        TWILIGHT_STRUCTURES = BUILDER.comment("Generate Overworld structures (vanilla and modded) in the Twilight Forest.")
                .define("twilightStructures", true);
        TWILIGHT_BIOMES = list("twilightBiomes", "Twilight Forest biomes that accept Overworld structures.", List.of(
                "twilightforest:forest", "twilightforest:dense_forest", "twilightforest:clearing",
                "twilightforest:oak_savannah", "twilightforest:firefly_forest", "twilightforest:mushroom_forest",
                "twilightforest:enchanted_forest", "twilightforest:snowy_forest", "twilightforest:swamp",
                "twilightforest:spooky_forest", "twilightforest:highlands", "twilightforest:underground",
                "twilightforest:highlands_underground"));
        TWILIGHT_BLACKLIST = list("twilightBlacklist",
                "Structures that are never added to the Twilight Forest. Structure id or mod id.",
                List.of("minecraft:ancient_city"));
        TWILIGHT_EXCLUDED_SOURCE_BIOMES = list("twilightExcludedSourceBiomes",
                "A structure whose Overworld biomes are all in this list is not added (ocean, very deep). Biome id or #tag.",
                List.of("#minecraft:is_ocean", "#minecraft:is_deep_ocean", "#minecraft:is_beach",
                        "#minecraft:is_river", "minecraft:deep_dark"));
        TWILIGHT_LANDMARK_MARGIN = BUILDER.comment("Minimum distance in blocks between an added structure and the center of a Twilight landmark.")
                .defineInRange("twilightLandmarkMargin", 48, 0, 112);
        TWILIGHT_EXTRA_BIOME_CHANCE = BUILDER.comment("Share of the ordinary Twilight forests replaced by biomes of the biomegentw-whitelist tag.")
                .defineInRange("twilightExtraBiomeChance", 0.35, 0.0, 1.0);
        TWILIGHT_EXTRA_BIOME_SIZE = BUILDER.comment("Size in blocks of each added biome patch.")
                .defineInRange("twilightExtraBiomeSize", 256, 64, 2048);
        DIMENSION_RULES = list("dimensionRules",
                "Where structures generate: 'structure_id_or_mod_id=dimension,dimension'. Only the listed dimensions are used; an empty list disables the structure. Example: 'minecraft:igloo=minecraft:overworld,twilightforest:twilight_forest'.",
                List.of());
        DISABLE_RUINED_PORTALS = BUILDER.comment("Do not generate ruined portals.")
                .define("disableRuinedPortals", true);
        TWILIGHT_ANCIENT_CITY = BUILDER.comment("Also generate ancient cities and other deep dark structures in the Twilight Forest (needs deepTwilightForest).")
                .define("twilightAncientCity", false);
        BURY_UNDERGROUND_STRUCTURES = BUILDER.comment("Move down underground structures that would stick out of the ground in a dimension they were added to. Otherwise they keep their declared height.")
                .define("buryUndergroundStructures", true);
        METEORITE_LAKE_FIX = BUILDER.comment("AE2 meteorite crater lakes use the sea level of the dimension instead of Y 63.")
                .define("meteoriteLakeFix", true);
        BUILDER.pop();

        BUILDER.push("anvil");
        ANVIL_DISENCHANTING = BUILDER.comment("An anvil landing on obsidian moves the enchantments of an item to books.")
                .define("anvilDisenchanting", true);
        BUILDER.pop();

        BUILDER.push("portals");
        CRYING_OBSIDIAN_PORTALS = BUILDER.comment("Crying obsidian is a valid Nether portal frame.")
                .define("cryingObsidianPortals", true);
        PERSISTENT_NETHER_PORTALS = BUILDER.comment("Nether portals stay when their frame is removed.")
                .define("persistentNetherPortals", true);
        END_FRAME_PORTALS = BUILDER.comment("Build End portals in a Nether-like frame, lit with eyes of ender.")
                .define("endFramePortals", true);
        END_FRAME_PORTAL_EYES = BUILDER.comment("Eyes of ender consumed to light a framed End portal.")
                .defineInRange("endFramePortalEyes", 12, 1, 64);
        NETHER_PORTAL_LINK_FIX = BUILDER.comment("Going back through a Nether portal returns you to the portal you came from.")
                .define("netherPortalLinkFix", true);
        END_PORTAL_LINK_FIX = BUILDER.comment("Leaving the End returns you next to the portal you entered.")
                .define("endPortalLinkFix", true);
        NETHER_PORTALS_EVERYWHERE = BUILDER.comment("Nether portals can be lit in any dimension.")
                .define("netherPortalsEverywhere", true);
        END_PORTALS_EVERYWHERE = BUILDER.comment("Framed End portals can be lit outside the Overworld.")
                .define("endPortalsEverywhere", true);
        BEDS_IN_ALL_DIMENSIONS = BUILDER.comment("Beds work in the Nether, the End and any other dimension instead of exploding.")
                .define("bedsInAllDimensions", true);
        WATER_IN_ALL_DIMENSIONS = BUILDER.comment("Water does not evaporate in the Nether or other ultra warm dimensions.")
                .define("waterInAllDimensions", true);
        DRAGON_EGG_EVERY_KILL = BUILDER.comment("Respawned Ender Dragons also leave a dragon egg.")
                .define("dragonEggEveryKill", true);
        WITHER_ESCAPES_UNBREAKABLE = BUILDER.comment("A Wither touching bedrock or other unbreakable blocks teleports away, so it cannot be trapped.")
                .define("witherEscapesUnbreakable", true);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private WorldServerConfig() {
    }

    private static ModConfigSpec.ConfigValue<List<? extends String>> list(String name, String comment, List<String> values) {
        Supplier<String> newElement = () -> "";
        return BUILDER.comment(comment).defineListAllowEmpty(name, values, newElement, value -> value instanceof String);
    }

    /** False while the config is not loaded (main menu), so every feature stays vanilla. */
    public static boolean enabled(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() && value.get();
    }
}
