package nadiendev.utilitiesextras.world;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Switches for the structures bundled with the mod ({@code utilitiesextras:<group>/<name>}).
 * Read live; a change only affects chunks generated afterwards.
 */
public final class UEStructureConfig {

    /** One group per supported mod; the group is the first folder of the structure id. */
    public static final List<String> GROUPS = List.of(
            "ad_astra", "ae2", "aether", "alexscaves", "alexsmobs", "ars_nouveau", "artifacts", "biomesoplenty",
            "biomeswevegone", "botania", "create", "epicfight", "iceandfire", "immersiveengineering",
            "irons_spellbooks", "mowziesmobs", "naturalist", "quark", "tconstruct", "twilightforest");

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
    private static final Map<String, ModConfigSpec.BooleanValue> GROUP_ENABLED = new LinkedHashMap<>();

    public static final ModConfigSpec SPEC;

    static {
        ENABLED = BUILDER.comment("Generate the structures added by Utilities Extras. Each group also needs its mod installed.")
                .define("addedStructures", true);
        Supplier<String> newElement = () -> "";
        BLACKLIST = BUILDER.comment("Structures that never generate, as 'utilitiesextras:group/name' or 'group/name'.")
                .defineListAllowEmpty("addedStructuresBlacklist", List.of(), newElement, value -> value instanceof String);
        BUILDER.push("structureGroups");
        for (String group : GROUPS) {
            String comment = group.equals("tconstruct")
                    ? "Tinkers' Construct structures, adapted to Hephaestus."
                    : "Structures for the mod '" + group + "'.";
            GROUP_ENABLED.put(group, BUILDER.comment(comment).define(group, true));
        }
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private UEStructureConfig() {
    }

    public static boolean isDisabled(ResourceLocation id) {
        if (!SPEC.isLoaded() || !id.getNamespace().equals(UtilitiesExtras.MOD_ID)) {
            return false;
        }
        int slash = id.getPath().indexOf('/');
        ModConfigSpec.BooleanValue group = slash < 0 ? null : GROUP_ENABLED.get(id.getPath().substring(0, slash));
        if (group == null) {
            return false;
        }
        List<? extends String> blacklist = BLACKLIST.get();
        return !ENABLED.get() || !group.get() || blacklist.contains(id.toString()) || blacklist.contains(id.getPath());
    }
}
