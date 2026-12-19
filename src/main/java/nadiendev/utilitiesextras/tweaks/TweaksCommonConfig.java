package nadiendev.utilitiesextras.tweaks;

import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** Ajustes COMMON: se editan desde el menú principal y dentro del mundo, y valen en cliente y servidor. */
public final class TweaksCommonConfig {

    private static final String KEY = "utilitiesextras.configuration.tweaks.";
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.translation(KEY + "mods").push("mods");
    }

    public static final ModConfigSpec.BooleanValue AD_ASTRA_FROM_TWILIGHT = bool("adAstraLaunchFromTwilight", true);
    public static final ModConfigSpec.BooleanValue AD_ASTRA_FROM_ALLTHEMODIUM = bool("adAstraLaunchFromAllthemodium", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SOLAR_ACTIVATOR_WHITELIST =
            list("solarActivatorWhitelist", List.of("twilightforest:twilight_forest"), "allthemodium:mining");
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SOLAR_ACTIVATOR_BLACKLIST =
            list("solarActivatorBlacklist", List.of(), "minecraft:the_nether");

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private TweaksCommonConfig() {
    }

    /** Seguro para llamar desde mixins que pueden ejecutarse sin la config cargada. */
    public static boolean isOn(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() && value.get();
    }

    /** Si la dimensión está en la lista; igual de seguro que {@link #isOn}. */
    public static boolean listed(ModConfigSpec.ConfigValue<List<? extends String>> list, Level level) {
        return SPEC.isLoaded() && list.get().contains(level.dimension().location().toString());
    }

    private static ModConfigSpec.BooleanValue bool(String name, boolean def) {
        return BUILDER.translation(KEY + name).define(name, def);
    }

    private static ModConfigSpec.ConfigValue<List<? extends String>> list(String name, List<String> def, String example) {
        return BUILDER.translation(KEY + name)
                .comment("Example: \"" + example + "\"")
                .defineListAllowEmpty(name, def, () -> example, o -> o instanceof String);
    }
}
