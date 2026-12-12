package nadiendev.utilitiesextras.world.compat;

import java.util.List;
import java.util.function.Supplier;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Lootr support options (server). Read them live, never copy them into static fields. */
public final class LootrSupportConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue SPECTRITE_DUNGEON;
    public static final ModConfigSpec.BooleanValue SPECTRITE_CHESTS;
    public static final ModConfigSpec.BooleanValue OTHER_MODS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_MODS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_BLOCKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXCEPTIONS;

    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("lootr");
        ENABLED = BUILDER.comment("Master switch. When Lootr is installed, loot chests of supported mods become Lootr chests (loot per player). Without Lootr they stay normal chests with their loot table.")
                .define("lootrSupport", true);
        SPECTRITE_DUNGEON = BUILDER.comment("Re:Spectrite dungeon: give its chests their loot table (low, mid and high tier) and make them Lootr chests when Lootr is installed.")
                .define("lootrSpectriteDungeon", true);
        SPECTRITE_CHESTS = BUILDER.comment("Also turn the special Spectrite chests of the dungeon into Lootr chests. If false they keep their own block but still get their loot table.")
                .define("lootrSpectriteChests", true);
        OTHER_MODS = BUILDER.comment("Turn chests and barrels with a loot table in structures of other supported mods (the compat structures of Utilities Extras and the mods below) into Lootr chests when Lootr does not convert them by itself.")
                .define("lootrOtherMods", true);
        EXTRA_MODS = list("lootrExtraMods", "Extra mod ids whose structures are also converted (besides the built-in list of supported mods).", List.of());
        EXTRA_BLOCKS = list("lootrExtraBlocks", "Extra block ids that are converted to Lootr chests when found with a loot table in a covered structure (for chest-like blocks that are not chest or barrel blocks).", List.of());
        EXCEPTIONS = list("lootrExceptions", "Never converted: structure ids (spectrite:foo), block ids (mod:chest) or mod ids.", List.of());
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private LootrSupportConfig() {
    }

    private static ModConfigSpec.ConfigValue<List<? extends String>> list(String name, String comment, List<String> values) {
        Supplier<String> newElement = () -> "";
        return BUILDER.comment(comment).defineListAllowEmpty(name, values, newElement, value -> value instanceof String);
    }

    public static boolean enabled(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() && ENABLED.get() && value.get();
    }
}
