package nadiendev.utilitiesextras.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Gives the Nether and the Twilight Forest Overworld-like negative layers by editing their json while
 * it is parsed. Nothing above the old floor changes shape.
 */
public final class DimensionDepth {

    private static final int MIN_Y = -64;
    private static final int DEEPSLATE_BLEND = 8;
    private static final String TWILIGHT = "twilightforest";

    private static final ResourceLocation NETHER_TYPE = ResourceLocation.withDefaultNamespace("the_nether");
    private static final ResourceLocation NETHER_NOISE = ResourceLocation.withDefaultNamespace("nether");
    private static final ResourceLocation NETHER_CAVE = ResourceLocation.withDefaultNamespace("nether_cave");
    private static final ResourceLocation TWILIGHT_TYPE =
            ResourceLocation.fromNamespaceAndPath(TWILIGHT, "twilight_forest_type");
    private static final ResourceLocation TWILIGHT_NOISE =
            ResourceLocation.fromNamespaceAndPath(TWILIGHT, "twilight_noise_gen");

    private DimensionDepth() {
    }

    public static JsonElement apply(ResourceKey<?> key, JsonElement json) {
        if (!WorldCommonConfig.SPEC.isLoaded() || !json.isJsonObject()) {
            return json;
        }
        ResourceLocation registry = key.registry();
        ResourceLocation id = key.location();
        JsonObject root = json.getAsJsonObject();
        boolean nether = WorldCommonConfig.DEEP_NETHER.get();
        boolean twilight = WorldCommonConfig.DEEP_TWILIGHT_FOREST.get();

        if (registry.equals(Registries.DIMENSION_TYPE.location())) {
            if (nether && id.equals(NETHER_TYPE) || twilight && id.equals(TWILIGHT_TYPE)) {
                int delta = lower(root);
                if (delta > 0 && root.has("logical_height")) {
                    root.addProperty("logical_height", root.get("logical_height").getAsInt() + delta);
                }
            }
        } else if (registry.equals(Registries.NOISE_SETTINGS.location()) && root.has("noise")) {
            if (nether && id.equals(NETHER_NOISE)) {
                lower(root.getAsJsonObject("noise"));
            } else if (twilight && id.equals(TWILIGHT_NOISE)) {
                lower(root.getAsJsonObject("noise"));
                if (WorldCommonConfig.TWILIGHT_DEEPSLATE.get()) {
                    addDeepslate(root, WorldCommonConfig.TWILIGHT_DEEPSLATE_TOP.get());
                }
            }
        } else if (nether && id.equals(NETHER_CAVE) && registry.equals(Registries.CONFIGURED_CARVER.location())) {
            deepenNetherCaves(root);
        } else if (twilight && id.getNamespace().equals(TWILIGHT)
                && registry.equals(Registries.CONFIGURED_FEATURE.location())) {
            addDeepslateOres(root);
        }
        return json;
    }

    private static int lower(JsonObject object) {
        if (!object.has("min_y") || !object.has("height")) {
            return 0;
        }
        int delta = object.get("min_y").getAsInt() - MIN_Y;
        if (delta <= 0) {
            return 0;
        }
        object.addProperty("min_y", MIN_Y);
        object.addProperty("height", object.get("height").getAsInt() + delta);
        return delta;
    }

    /** Same rule as the Overworld one, last in the sequence so surface materials keep priority. */
    private static void addDeepslate(JsonObject noiseSettings, int top) {
        JsonObject surface = noiseSettings.getAsJsonObject("surface_rule");
        if (surface == null || !surface.has("sequence")) {
            return;
        }
        JsonObject gradient = new JsonObject();
        gradient.addProperty("type", "minecraft:vertical_gradient");
        gradient.addProperty("random_name", "minecraft:deepslate");
        gradient.add("true_at_and_below", absolute(top - DEEPSLATE_BLEND));
        gradient.add("false_at_and_above", absolute(top));

        JsonObject state = blockState("minecraft:deepslate");
        JsonObject properties = new JsonObject();
        properties.addProperty("axis", "y");
        state.add("Properties", properties);
        JsonObject block = new JsonObject();
        block.addProperty("type", "minecraft:block");
        block.add("result_state", state);

        JsonObject condition = new JsonObject();
        condition.addProperty("type", "minecraft:condition");
        condition.add("if_true", gradient);
        condition.add("then_run", block);
        surface.getAsJsonArray("sequence").add(condition);
    }

    /** Twilight ores only replace stone; without this the deepslate layers would have none. */
    private static void addDeepslateOres(JsonObject feature) {
        if (!feature.has("type") || !feature.get("type").getAsString().equals("minecraft:ore")) {
            return;
        }
        JsonArray targets = feature.getAsJsonObject("config").getAsJsonArray("targets");
        JsonArray added = new JsonArray();
        for (JsonElement element : targets) {
            JsonObject target = element.getAsJsonObject();
            String name = target.getAsJsonObject("state").get("Name").getAsString();
            JsonObject rule = target.getAsJsonObject("target");
            if (name.startsWith("minecraft:") && name.endsWith("_ore") && !name.contains("deepslate_")
                    && rule.has("tag") && rule.get("tag").getAsString().equals("minecraft:stone_ore_replaceables")) {
                JsonObject deepRule = new JsonObject();
                deepRule.addProperty("predicate_type", "minecraft:tag_match");
                deepRule.addProperty("tag", "minecraft:deepslate_ore_replaceables");
                JsonObject deepTarget = new JsonObject();
                deepTarget.add("state", blockState(name.replace("minecraft:", "minecraft:deepslate_")));
                deepTarget.add("target", deepRule);
                added.add(deepTarget);
            }
        }
        targets.addAll(added);
    }

    /** Vanilla Nether caves start at Y 0; let them reach the new layers. */
    private static void deepenNetherCaves(JsonObject carver) {
        JsonObject config = carver.getAsJsonObject("config");
        if (config != null && config.has("y") && config.getAsJsonObject("y").has("min_inclusive")) {
            JsonObject anchor = new JsonObject();
            anchor.addProperty("above_bottom", 8);
            config.getAsJsonObject("y").add("min_inclusive", anchor);
        }
    }

    private static JsonObject absolute(int y) {
        JsonObject anchor = new JsonObject();
        anchor.addProperty("absolute", y);
        return anchor;
    }

    private static JsonObject blockState(String name) {
        JsonObject state = new JsonObject();
        state.addProperty("Name", name);
        return state;
    }
}
