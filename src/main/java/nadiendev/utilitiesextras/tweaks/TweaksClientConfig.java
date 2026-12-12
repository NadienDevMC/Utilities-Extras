package nadiendev.utilitiesextras.tweaks;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TweaksClientConfig {

    private static final String KEY = "utilitiesextras.configuration.tweaks.";
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DISABLE_RECIPE_BOOK = bool("disableRecipeBook", true);
    public static final ModConfigSpec.BooleanValue HIDE_ADVANCEMENT_TOASTS = bool("hideAdvancementToasts", true);
    public static final ModConfigSpec.BooleanValue HIDE_RECIPE_TOASTS = bool("hideRecipeToasts", true);
    public static final ModConfigSpec.BooleanValue HIDE_TUTORIAL = bool("hideTutorial", true);
    public static final ModConfigSpec.BooleanValue HIDE_SYSTEM_TOASTS = bool("hideSystemToasts", true);
    public static final ModConfigSpec.BooleanValue HIDE_OTHER_VANILLA_TOASTS = bool("hideOtherVanillaToasts", true);
    public static final ModConfigSpec.BooleanValue HIDE_MOD_TOASTS = bool("hideModToasts", false);
    public static final ModConfigSpec.BooleanValue EMPTY_WORLD_LIST = bool("emptyWorldList", true);
    public static final ModConfigSpec.BooleanValue HIDE_PREPARING_WORLD_SCREEN = bool("hidePreparingWorldScreen", true);
    public static final ModConfigSpec.BooleanValue HIDE_FIRE_OVERLAY = bool("hideFireOverlay", true);
    public static final ModConfigSpec.BooleanValue CLEAR_LAVA_VISION = bool("clearLavaVision", true);

    public static final ModConfigSpec.BooleanValue SEAMLESS_DIMENSION_CHANGE = bool("seamlessDimensionChange", true);
    public static final ModConfigSpec.BooleanValue NO_PORTAL_ANIMATION = bool("noPortalAnimation", true);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW = bool("portalView", true);
    public static final ModConfigSpec.IntValue PORTAL_VIEW_DISTANCE = integer("portalViewDistance", 24, 4, 48);
    public static final ModConfigSpec.IntValue PORTAL_VIEW_RESOLUTION = integer("portalViewResolution", 50, 25, 100);
    public static final ModConfigSpec.IntValue PORTAL_VIEW_MAX = integer("portalViewMaxPortals", 2, 1, 4);
    public static final ModConfigSpec.IntValue PORTAL_VIEW_OPACITY = integer("portalViewOpacity", 85, 20, 100);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_OTHER_MODS = bool("portalViewOtherMods", true);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_END_PORTALS = bool("portalViewEndPortals", true);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_SOFT_EDGE = bool("portalViewSoftEdge", true);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_ENTITIES = bool("portalViewEntities", false);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_BLOCK_ENTITIES = bool("portalViewBlockEntities", false);
    public static final ModConfigSpec.BooleanValue PORTAL_VIEW_LIVE = bool("portalViewLive", true);

    public static final ModConfigSpec.BooleanValue PORTAL_INTERACT = bool("portalInteractClient", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private TweaksClientConfig() {
    }

    public static boolean isOn(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() && value.get();
    }

    private static ModConfigSpec.BooleanValue bool(String name, boolean def) {
        return BUILDER.translation(KEY + name).define(name, def);
    }

    private static ModConfigSpec.IntValue integer(String name, int def, int min, int max) {
        return BUILDER.translation(KEY + name).defineInRange(name, def, min, max);
    }
}
