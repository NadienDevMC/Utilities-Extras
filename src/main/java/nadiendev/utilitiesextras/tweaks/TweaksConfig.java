package nadiendev.utilitiesextras.tweaks;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Arrays;
import java.util.List;

public final class TweaksConfig {

    private static final String KEY = "utilitiesextras.configuration.tweaks.";
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        push("gameplay");
    }

    public static final ModConfigSpec.BooleanValue END_VOID_RETURN = bool("endVoidReturn", true);
    public static final ModConfigSpec.BooleanValue DISABLE_WANDERING_TRADER = bool("disableWanderingTrader", true);
    public static final ModConfigSpec.BooleanValue DISABLE_PHANTOMS = bool("disablePhantoms", true);
    public static final ModConfigSpec.BooleanValue ALLOW_OFFHAND = bool("allowOffhand", true);
    /** "dimension" o "dimension;false"; las no nombradas siguen la gamerule keepInventory. */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> KEEP_INVENTORY_DIMENSIONS =
            BUILDER.translation(KEY + "keepInventoryDimensions")
                    .comment("Per dimension keep inventory. \"minecraft:the_end\" keeps it there, \"minecraft:the_nether;false\" drops it there.",
                            "Dimensions not listed follow the keepInventory game rule.")
                    .defineListAllowEmpty("keepInventoryDimensions", List.of(), () -> "minecraft:the_end",
                            o -> o instanceof String entry && entry.contains(":"));

    static {
        BUILDER.pop();
        push("legacyPvp");
    }

    public static final ModConfigSpec.BooleanValue LEGACY_PVP = bool("legacyPvp", false);
    public static final ModConfigSpec.BooleanValue LEGACY_NO_SWEEP = bool("legacyNoSweep", true);
    public static final ModConfigSpec.BooleanValue LEGACY_SPRINT_CRITS = bool("legacySprintCrits", true);

    static {
        BUILDER.pop();
        push("dimensionLock");
    }

    public static final ModConfigSpec.BooleanValue DIMENSION_LOCK = bool("dimensionLock", true);
    public static final ModConfigSpec.BooleanValue DIMENSION_LOCK_CREATIVE_BYPASS = bool("dimensionLockCreativeBypass", true);
    /** "dimension" bloquea del todo; "dimension;item;cantidad;consumir" exige el ítem. */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DIMENSION_RULES =
            list("dimensionRules", List.of(), "minecraft:the_end;minecraft:ender_eye;1;false");

    static {
        BUILDER.pop();
        push("rtp");
    }

    public static final ModConfigSpec.BooleanValue RTP = bool("rtpEnabled", true);
    public static final ModConfigSpec.IntValue RTP_COOLDOWN = integer("rtpCooldown", 300, 0, 86400);
    public static final ModConfigSpec.IntValue RTP_MIN_RADIUS = integer("rtpMinRadius", 500, 0, 1_000_000);
    public static final ModConfigSpec.IntValue RTP_MAX_RADIUS = integer("rtpMaxRadius", 5000, 16, 1_000_000);
    public static final ModConfigSpec.IntValue RTP_ATTEMPTS = integer("rtpAttempts", 16, 1, 100);
    public static final ModConfigSpec.BooleanValue RTP_AVOID_CLAIMS = bool("rtpAvoidClaims", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> RTP_BLOCKED_DIMENSIONS =
            list("rtpBlockedDimensions", List.of("minecraft:the_end"), "minecraft:the_nether");

    static {
        BUILDER.pop();
        push("claims");
    }

    public static final ModConfigSpec.BooleanValue CLAIMS_COMMAND = bool("claimsCommand", true);
    public static final ModConfigSpec.IntValue CLAIMS_PERMISSION = integer("claimsPermission", 2, 2, 4);

    static {
        BUILDER.pop();
        push("boneMeal");
    }

    public static final ModConfigSpec.BooleanValue BONE_MEAL = bool("boneMealEnabled", true);
    public static final ModConfigSpec.BooleanValue BONE_MEAL_SUGAR_CANE = bool("boneMealSugarCane", true);
    public static final ModConfigSpec.BooleanValue BONE_MEAL_CACTUS = bool("boneMealCactus", true);
    public static final ModConfigSpec.BooleanValue BONE_MEAL_NETHER_WART = bool("boneMealNetherWart", true);
    public static final ModConfigSpec.BooleanValue BONE_MEAL_VINES = bool("boneMealVines", true);
    public static final ModConfigSpec.BooleanValue BONE_MEAL_LILY_PAD = bool("boneMealLilyPad", true);
    public static final ModConfigSpec.BooleanValue BONE_MEAL_CHORUS = bool("boneMealChorus", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BONE_MEAL_EXTRA =
            list("boneMealExtraBlocks", List.of(), "minecraft:bamboo_sapling");

    static {
        BUILDER.pop();
        push("portals");
    }

    public static final ModConfigSpec.BooleanValue PORTAL_PRELOAD = bool("portalPreload", true);
    public static final ModConfigSpec.IntValue PORTAL_PRELOAD_RADIUS = integer("portalPreloadRadius", 3, 1, 6);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_SERVER = bool("portalViewServer", true);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_MODDED = bool("portalViewModded", true);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_END = bool("portalViewEnd", true);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_EXTRAS = bool("portalViewExtras", true);
    public static final ModConfigSpec.BooleanValue PORTAL_INTERACT = bool("portalInteract", true);
    public static final ModConfigSpec.BooleanValue PORTAL_INTERACT_DROPS_TO_PLAYER = bool("portalInteractDropsToPlayer", false);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_LIVE = bool("portalViewLive", true);

    static {
        BUILDER.pop();
        push("mods");
    }

    public static final ModConfigSpec.BooleanValue AE_FORCE_CHANNEL_MODE = bool("aeForceChannelMode", true);
    public static final ModConfigSpec.ConfigValue<String> AE_CHANNEL_MODE = BUILDER
            .translation(KEY + "aeChannelMode")
            .defineInList("aeChannelMode", "X4", Arrays.asList("DEFAULT", "X2", "X3", "X4", "INFINITE"));
    public static final ModConfigSpec.BooleanValue FLUX_DEFAULT_WIRELESS = bool("fluxDefaultWireless", true);
    public static final ModConfigSpec.BooleanValue FLUX_CHARGE_INVENTORY = bool("fluxChargeInventory", true);
    public static final ModConfigSpec.BooleanValue FLUX_DISABLE_CHUNK_LOADING = bool("fluxDisableChunkLoading", true);
    public static final ModConfigSpec.BooleanValue ATM_TWILIGHT_TELEPORT_PAD = bool("atmTwilightTeleportPad", true);
    public static final ModConfigSpec.BooleanValue ENDERIO_GRAINS_ANY_DIMENSION = bool("enderioGrainsAnyDimension", true);
    public static final ModConfigSpec.BooleanValue INSTANT_PORTALS = bool("instantPortals", true);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private TweaksConfig() {
    }

    /** Seguro para llamar desde mixins que pueden ejecutarse sin la config del servidor cargada. */
    public static boolean isOn(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() && value.get();
    }

    private static void push(String name) {
        BUILDER.translation(KEY + name).push(name);
    }

    private static ModConfigSpec.BooleanValue bool(String name, boolean def) {
        return BUILDER.translation(KEY + name).define(name, def);
    }

    private static ModConfigSpec.IntValue integer(String name, int def, int min, int max) {
        return BUILDER.translation(KEY + name).defineInRange(name, def, min, max);
    }

    private static ModConfigSpec.ConfigValue<List<? extends String>> list(String name, List<String> def, String example) {
        return BUILDER.translation(KEY + name)
                .comment("Example: \"" + example + "\"")
                .defineListAllowEmpty(name, def, () -> example, o -> o instanceof String);
    }
}
