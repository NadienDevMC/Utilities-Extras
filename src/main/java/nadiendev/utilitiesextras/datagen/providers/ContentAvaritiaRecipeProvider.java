package nadiendev.utilitiesextras.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.ContentFeatureCondition;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

/** Recetas de la mesa de Avaritia en JSON, para no depender del mod al compilar. */
public class ContentAvaritiaRecipeProvider implements DataProvider {

    private final PackOutput.PathProvider paths;

    public ContentAvaritiaRecipeProvider(PackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> files = new ArrayList<>();
        files.add(save(cache, "blaze_spear", 2, Map.of(
                        "A", "minecraft:bone_block", "B", "avaritia:diamond_lattice", "C", "avaritia:blaze_cube",
                        "D", "minecraft:blaze_powder", "E", "minecraft:soul_soil"),
                " A DC", " ADCD", "  ED ", " E AA", "B    "));
        files.add(save(cache, "crystal_spear", 3, Map.of(
                        "A", "avaritia:crystal_matrix", "B", "avaritia:neutron", "C", "avaritia:crystal_matrix_ingot"),
                "   C CA", "   CCAC", "  CAAC ", "   BACC", "  B C  ", " B     ", "A      "));
        files.add(save(cache, "infinity_spear", 4, Map.of(
                        "A", "avaritia:crystal_matrix", "C", "avaritia:crystal_matrix_ingot",
                        "I", "avaritia:infinity_ingot", "N", "avaritia:neutron_ingot", "X", "avaritia:infinity_catalyst"),
                "    C  II", "    CCIII", "   CAAXI ", "     NAC ", "    N ACC", "   N  C  ", "  N      ",
                "CN       ", "AC       "));
        return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
    }

    private CompletableFuture<?> save(CachedOutput cache, String name, int tier, Map<String, String> keys,
                                      String... rows) {
        JsonObject loaded = new JsonObject();
        loaded.addProperty("type", "neoforge:mod_loaded");
        loaded.addProperty("modid", "avaritia");
        JsonObject feature = new JsonObject();
        feature.addProperty("type", "utilitiesextras:content_feature");
        feature.addProperty("feature", ContentFeatureCondition.AVARITIA_SPEARS);
        JsonArray conditions = new JsonArray();
        conditions.add(loaded);
        conditions.add(feature);

        JsonObject key = new JsonObject();
        new TreeMap<>(keys).forEach((symbol, item) -> {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", item);
            key.add(symbol, ingredient);
        });
        JsonArray pattern = new JsonArray();
        for (String row : rows) {
            pattern.add(row);
        }
        JsonObject result = new JsonObject();
        result.addProperty("count", 1);
        result.addProperty("id", UtilitiesExtras.id(name).toString());

        JsonObject recipe = new JsonObject();
        recipe.add("neoforge:conditions", conditions);
        recipe.addProperty("type", "avaritia:shaped_table");
        recipe.add("key", key);
        recipe.add("pattern", pattern);
        recipe.add("result", result);
        recipe.addProperty("tier", tier);
        return DataProvider.saveStable(cache, recipe, paths.json(UtilitiesExtras.id(name)));
    }

    @Override
    public String getName() {
        return "Utilities Extras Avaritia Recipes";
    }
}
