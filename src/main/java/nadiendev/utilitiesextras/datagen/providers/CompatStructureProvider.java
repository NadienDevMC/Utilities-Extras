package nadiendev.utilitiesextras.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Estructuras para otros mods (ver META-INF/LICENSE-compat-structure.txt). Son JSON de datapack que
 * solo cargan con su mod instalado, asÃ­ que se escriben sin necesitar los registros de ese mod.
 * <p>
 * En las etiquetas de bioma, "?" marca una entrada opcional. En los pools, "~" significa
 * terrain_matching y "n*" el peso (1 si no se pone).
 */
public class CompatStructureProvider implements DataProvider {

    private static final String SURFACE = "surface_structures";
    private static final String UNDERGROUND = "underground_structures";
    private static final String DECORATION = "underground_decoration";
    private static final String THIN = "beard_thin";
    private static final String BOX = "beard_box";
    private static final String NONE = "none";
    private static final String SURFACE_HEIGHT = "WORLD_SURFACE_WG";
    private static final String OCEAN_FLOOR = "OCEAN_FLOOR_WG";

    private final PackOutput.PathProvider structures;
    private final PackOutput.PathProvider sets;
    private final PackOutput.PathProvider pools;
    private final PackOutput.PathProvider biomeTags;
    private final List<CompletableFuture<?>> files = new ArrayList<>();
    private CachedOutput cache;

    public CompatStructureProvider(PackOutput output) {
        this.structures = output.createPathProvider(PackOutput.Target.DATA_PACK, "worldgen/structure");
        this.sets = output.createPathProvider(PackOutput.Target.DATA_PACK, "worldgen/structure_set");
        this.pools = output.createPathProvider(PackOutput.Target.DATA_PACK, "worldgen/template_pool");
        this.biomeTags = output.createPathProvider(PackOutput.Target.DATA_PACK, "tags/worldgen/biome");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        cache = output;
        files.clear();
        addAdAstra();
        addAe2();
        addAether();
        addAlexscaves();
        addAlexsmobs();
        addArsNouveau();
        addArtifacts();
        addBiomesoplenty();
        addBiomeswevegone();
        addBotania();
        addCreate();
        addEpicfight();
        addIceandfire();
        addImmersiveengineering();
        addIronsSpellbooks();
        addMowziesmobs();
        addNaturalist();
        addQuark();
        addTconstruct();
        addTwilightforest();
        return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Utilities Extras Compat Structures";
    }

    /** Estructura jigsaw, su structure_set y su etiqueta de biomas. */
    private void structure(String name, String mod, String startPool, String step, String terrain, String heightmap,
                           int height, int size, int maxDistance, int salt, int spacing, int separation,
                           String... biomes) {
        JsonObject structure = conditional(mod);
        structure.addProperty("type", "minecraft:jigsaw");
        structure.addProperty("start_pool", id(startPool));
        structure.addProperty("size", size);
        JsonObject startHeight = new JsonObject();
        startHeight.addProperty("absolute", height);
        structure.add("start_height", startHeight);
        if (heightmap != null) {
            structure.addProperty("project_start_to_heightmap", heightmap);
        }
        structure.addProperty("step", step);
        structure.addProperty("terrain_adaptation", terrain);
        structure.add("spawn_overrides", new JsonObject());
        structure.addProperty("biomes", "#" + id("has_structure/" + name));
        structure.addProperty("use_expansion_hack", false);
        structure.addProperty("max_distance_from_center", maxDistance);
        save(structures, name, structure);

        JsonObject placement = new JsonObject();
        placement.addProperty("type", "minecraft:random_spread");
        placement.addProperty("spread_type", "linear");
        placement.addProperty("salt", salt);
        placement.addProperty("spacing", spacing);
        placement.addProperty("separation", separation);
        JsonObject entry = new JsonObject();
        entry.addProperty("structure", id(name));
        entry.addProperty("weight", 1);
        JsonArray entries = new JsonArray();
        entries.add(entry);
        JsonObject set = conditional(mod);
        set.add("placement", placement);
        set.add("structures", entries);
        save(sets, name, set);

        JsonArray values = new JsonArray();
        for (String biome : biomes) {
            if (biome.startsWith("?")) {
                JsonObject optional = new JsonObject();
                optional.addProperty("id", biome.substring(1));
                optional.addProperty("required", false);
                values.add(optional);
            } else {
                values.add(biome);
            }
        }
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        tag.add("values", values);
        save(biomeTags, "has_structure/" + name, tag);
    }

    private void pool(String name, String mod, String... entries) {
        JsonArray elements = new JsonArray();
        for (String text : entries) {
            int star = text.indexOf('*');
            int weight = star < 0 ? 1 : Integer.parseInt(text.substring(0, star));
            String location = text.substring(star + 1);
            boolean matching = location.startsWith("~");
            JsonObject element = new JsonObject();
            element.addProperty("element_type", "minecraft:single_pool_element");
            element.addProperty("location", id(matching ? location.substring(1) : location));
            element.addProperty("projection", matching ? "terrain_matching" : "rigid");
            element.addProperty("processors", "minecraft:empty");
            JsonObject weighted = new JsonObject();
            weighted.addProperty("weight", weight);
            weighted.add("element", element);
            elements.add(weighted);
        }
        JsonObject pool = conditional(mod);
        pool.addProperty("fallback", "minecraft:empty");
        pool.add("elements", elements);
        save(pools, name, pool);
    }

    private static String id(String path) {
        return path.contains(":") ? path : UtilitiesExtras.id(path).toString();
    }

    private static JsonObject conditional(String mod) {
        JsonObject loaded = new JsonObject();
        loaded.addProperty("type", "neoforge:mod_loaded");
        loaded.addProperty("modid", mod);
        JsonArray conditions = new JsonArray();
        conditions.add(loaded);
        JsonObject json = new JsonObject();
        json.add("neoforge:conditions", conditions);
        return json;
    }

    private void save(PackOutput.PathProvider paths, String name, JsonObject json) {
        files.add(DataProvider.saveStable(cache, json, paths.json(UtilitiesExtras.id(name))));
    }

    private void addAdAstra() {
        structure("ad_astra/cheese_cart", "ad_astra", "ad_astra/cheese_cart", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                10734463, 96, 84, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("ad_astra/mars_ice", "ad_astra", "ad_astra/mars_ice", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                10304676, 54, 44, "?ad_astra:martian_wastelands");
        structure("ad_astra/mars_rover", "ad_astra", "ad_astra/mars_rover", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                89167819, 105, 95, "?ad_astra:martian_wastelands");
        structure("ad_astra/moon_meteor", "ad_astra", "ad_astra/moon_meteor", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                65038634, 42, 34, "?ad_astra:lunar_wastelands");
        structure("ad_astra/moon_sphere_1", "ad_astra", "ad_astra/moon_sphere_1", SURFACE, THIN, SURFACE_HEIGHT, 0, 7, 116,
                76038634, 67, 34, "?ad_astra:lunar_wastelands");
        structure("ad_astra/moon_station", "ad_astra", "ad_astra/moon_station", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                74217133, 124, 114, "?ad_astra:lunar_wastelands");
        pool("ad_astra/cheese_cart", "ad_astra", "ad_astra/cheese_cart");
        pool("ad_astra/mars_ice", "ad_astra", "ad_astra/mars_ice");
        pool("ad_astra/mars_rover", "ad_astra", "ad_astra/mars_rover");
        pool("ad_astra/moon_meteor", "ad_astra", "~ad_astra/moon_meteor");
        pool("ad_astra/moon_sphere_1", "ad_astra", "ad_astra/moon_station/moon_sphere_1");
        pool("ad_astra/moon_station", "ad_astra", "ad_astra/moon_station");
        pool("ad_astra/moon_station/moon_sphere_second", "ad_astra", "ad_astra/moon_station/moon_sphere_2");
        pool("ad_astra/moon_station/moon_station_additional", "ad_astra", "3*ad_astra/moon_station/moon_car_1", "2*ad_astra/moon_station/moon_car_2", "2*ad_astra/moon_station/moon_car_3", "2*ad_astra/moon_station/moon_car_4");
        pool("ad_astra/moon_station/moon_station_additional_space", "ad_astra", "ad_astra/moon_station/moon_space");
        pool("ad_astra/moon_station/moon_street", "ad_astra", "3*~ad_astra/moon_station/moon_street/moon_path", "2*~ad_astra/moon_station/moon_street/moon_path_1", "2*~ad_astra/moon_station/moon_street/moon_path_2", "2*~ad_astra/moon_station/moon_street/moon_path_3", "2*~ad_astra/moon_station/moon_street/moon_path_4");
    }

    private void addAe2() {
        structure("ae2/ae2_mini_system", "ae2", "ae2/ae2_mini_system", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                62543422, 24, 10, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        pool("ae2/ae2_mini_system", "ae2", "ae2/ae2_mini_system");
    }

    private void addAether() {
        structure("aether/aether_portal", "aether", "aether/aether_portal/start_pool", SURFACE, NONE, null, 150, 1, 128,
                43690526, 127, 107, "minecraft:snowy_plains", "#minecraft:is_taiga", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna", "?#aether:is_aether", "minecraft:plains", "#minecraft:is_forest", "minecraft:dark_forest", "minecraft:cherry_grove", "minecraft:desert");
        structure("aether/aether_portal_gate", "aether", "aether/aether_portal_gate", SURFACE, NONE, null, 150, 7, 128,
                28213222, 137, 120, "?#aether:is_aether");
        structure("aether/cloud_gift", "aether", "aether/cloud_gift", SURFACE, NONE, null, 150, 1, 128,
                97413686, 87, 80, "?#aether:is_aether");
        structure("aether/temple_moa", "aether", "aether/temple_moa", SURFACE, THIN, SURFACE_HEIGHT, 70, 1, 116,
                27213322, 157, 140, "?#aether:is_aether");
        pool("aether/aether_gate/aether_additional", "aether", "3*aether/aether_gate/aether_gate_1", "2*aether/aether_gate/aether_gate_2", "2*aether/aether_gate/aether_gate_3", "2*aether/aether_gate/aether_gate_4", "2*aether/aether_gate/nether_portal");
        pool("aether/aether_gate/aether_street", "aether", "3*aether/aether_gate/aether_street/aether_path_0", "2*aether/aether_gate/aether_street/aether_path_1", "2*aether/aether_gate/aether_street/aether_path_2", "2*aether/aether_gate/aether_street/aether_path_3", "2*aether/aether_gate/aether_street/aether_path_4");
        pool("aether/aether_portal/start_pool", "aether", "4*aether/aether_portal/aether_portal_1", "4*aether/aether_portal/aether_portal_2", "4*aether/aether_portal/aether_portal_3", "4*aether/aether_portal/aether_portal_4", "4*aether/aether_portal/aether_portal_5", "4*aether/aether_portal/aether_portal_6", "4*aether/aether_portal/aether_portal_7", "4*aether/aether_portal/aether_portal_8", "4*aether/aether_portal/aether_portal_9", "4*aether/aether_portal/aether_portal_10", "2*aether/aether_portal/aether_giant_portal_1", "2*aether/aether_portal/aether_giant_portal_2", "2*aether/aether_portal/aether_giant_portal_3");
        pool("aether/aether_portal_gate", "aether", "aether/aether_gate/aether_portal_gate");
        pool("aether/cloud_gift", "aether", "aether/cloud_gift");
        pool("aether/temple_moa", "aether", "aether/temple_moa");
    }

    private void addAlexscaves() {
        structure("alexscaves/hmmm", "alexscaves", "alexscaves/hmmm", UNDERGROUND, THIN, null, -30, 1, 116,
                59998906, 10, 5, "?alexscaves:forlorn_hollows");
        structure("alexscaves/large_magnet", "alexscaves", "alexscaves/large_magnet", UNDERGROUND, BOX, null, 0, 1, 116,
                59341125, 10, 4, "?alexscaves:magnetic_caves");
        structure("alexscaves/mine_path_3", "alexscaves", "alexscaves/mine_path_3", UNDERGROUND, BOX, null, 0, 3, 116,
                34097584, 24, 18, "?alexscaves:toxic_caves");
        structure("alexscaves/nuke_trap", "alexscaves", "alexscaves/nuke_trap", UNDERGROUND, BOX, null, 0, 1, 116,
                45097384, 10, 4, "?alexscaves:toxic_caves");
        structure("alexscaves/pewen_campfire", "alexscaves", "alexscaves/pewen_campfire", UNDERGROUND, THIN, null, -30, 1, 116,
                92950050, 10, 5, "?alexscaves:primordial_caves");
        structure("alexscaves/pewen_house", "alexscaves", "alexscaves/pewen_house", UNDERGROUND, THIN, null, -30, 1, 116,
                48716695, 7, 3, "?alexscaves:primordial_caves");
        pool("alexscaves/hmmm", "alexscaves", "alexscaves/hmmm");
        pool("alexscaves/large_magnet", "alexscaves", "alexscaves/large_magnet");
        pool("alexscaves/mine_path_3", "alexscaves", "alexscaves/uranium_mine/mine_path_3");
        pool("alexscaves/nuke_trap", "alexscaves", "alexscaves/nuke_trap");
        pool("alexscaves/pewen_campfire", "alexscaves", "alexscaves/pewen_campfire");
        pool("alexscaves/pewen_house", "alexscaves", "alexscaves/pewen_house");
        pool("alexscaves/uranium_mine/new_uranium_mine", "alexscaves", "3*alexscaves/uranium_mine/mine_path_2", "alexscaves/uranium_mine/mine_path_3");
        pool("alexscaves/uranium_mine/old_uranium_mine", "alexscaves", "3*alexscaves/uranium_mine/mine_path_1", "alexscaves/uranium_mine/mine_path_3");
    }

    private void addAlexsmobs() {
        structure("alexsmobs/banana_palm", "alexsmobs", "alexsmobs/banana_palm", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                27869719, 80, 60, "minecraft:jungle", "minecraft:sparse_jungle");
        structure("alexsmobs/swamp_pond", "alexsmobs", "alexsmobs/swamp_pond", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                62230835, 100, 80, "minecraft:swamp");
        structure("alexsmobs/zoo", "alexsmobs", "alexsmobs/zoo", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                75328789, 129, 100, "minecraft:swamp", "#minecraft:is_forest", "minecraft:plains", "minecraft:savanna", "minecraft:desert");
        structure("alexsmobs/zoo_part_1", "alexsmobs", "alexsmobs/zoo_part_1", SURFACE, THIN, SURFACE_HEIGHT, 0, 20, 116,
                23128789, 120, 80, "#minecraft:is_forest", "minecraft:plains");
        pool("alexsmobs/banana_palm", "alexsmobs", "alexsmobs/banana_palm");
        pool("alexsmobs/large_zoo/big_cage", "alexsmobs", "2*alexsmobs/large_zoo/big_cage/acacia", "2*alexsmobs/large_zoo/big_cage/crab", "2*alexsmobs/large_zoo/big_cage/hyena", "2*alexsmobs/large_zoo/big_cage/otter", "2*alexsmobs/large_zoo/big_cage/polar_bear");
        pool("alexsmobs/large_zoo/bonus_cage", "alexsmobs", "2*alexsmobs/large_zoo/bonus_cage/bone", "2*alexsmobs/large_zoo/bonus_cage/dirt", "2*alexsmobs/large_zoo/bonus_cage/eat");
        pool("alexsmobs/large_zoo/large_cage", "alexsmobs", "2*alexsmobs/large_zoo/large_cage/lion", "2*alexsmobs/large_zoo/large_cage/penguins");
        pool("alexsmobs/large_zoo/middle_cage", "alexsmobs", "2*alexsmobs/large_zoo/middle_cage/bee", "2*alexsmobs/large_zoo/middle_cage/crocodile", "2*alexsmobs/large_zoo/middle_cage/tiger");
        pool("alexsmobs/large_zoo/part_1", "alexsmobs", "alexsmobs/large_zoo/zoo_part_3");
        pool("alexsmobs/large_zoo/part_2", "alexsmobs", "alexsmobs/large_zoo/zoo_part_4");
        pool("alexsmobs/large_zoo/part_3", "alexsmobs", "alexsmobs/large_zoo/zoo_part_2");
        pool("alexsmobs/large_zoo/small_cage", "alexsmobs", "2*alexsmobs/large_zoo/small_cage/cage_1", "2*alexsmobs/large_zoo/small_cage/cage_2", "2*alexsmobs/large_zoo/small_cage/cage_3", "2*alexsmobs/large_zoo/small_cage/cage_4", "2*alexsmobs/large_zoo/small_cage/cage_5", "2*alexsmobs/large_zoo/small_cage/cage_6", "2*alexsmobs/large_zoo/small_cage/cage_7", "2*alexsmobs/large_zoo/small_cage/cage_8");
        pool("alexsmobs/large_zoo/terrarium_cage", "alexsmobs", "2*alexsmobs/large_zoo/terrarium_cage/snake", "2*alexsmobs/large_zoo/terrarium_cage/turtle");
        pool("alexsmobs/swamp_pond", "alexsmobs", "alexsmobs/swamp_pond");
        pool("alexsmobs/swamp_pond/swamp_pond_bottom", "alexsmobs", "alexsmobs/swamp_pond_bottom");
        pool("alexsmobs/zoo", "alexsmobs", "alexsmobs/zoo");
        pool("alexsmobs/zoo_part_1", "alexsmobs", "alexsmobs/large_zoo/zoo_part_1");
    }

    private void addArsNouveau() {
        structure("ars_nouveau/ars_tower", "ars_nouveau", "ars_nouveau/ars_tower", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                96948369, 84, 70, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:snowy_plains");
        structure("ars_nouveau/forest_magic", "ars_nouveau", "ars_nouveau/forest_magic", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                90918032, 88, 77, "#minecraft:is_forest");
        structure("ars_nouveau/ice_nest", "ars_nouveau", "ars_nouveau/ice_nest", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                82685771, 94, 87, "#minecraft:is_taiga", "minecraft:snowy_plains");
        structure("ars_nouveau/magic_house", "ars_nouveau", "ars_nouveau/magic_house", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                26180681, 94, 84, "#minecraft:is_forest");
        structure("ars_nouveau/mutant_tree", "ars_nouveau", "ars_nouveau/mutant_tree/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                84045777, 102, 95, "minecraft:plains");
        structure("ars_nouveau/ritual", "ars_nouveau", "ars_nouveau/ritual", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                70459707, 67, 50, "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna");
        structure("ars_nouveau/tree_1", "ars_nouveau", "ars_nouveau/tree_1", SURFACE, THIN, SURFACE_HEIGHT, 0, 7, 116,
                69948369, 94, 70, "minecraft:plains");
        structure("ars_nouveau/wild_nest", "ars_nouveau", "ars_nouveau/wild_nest", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                79273251, 90, 70, "#minecraft:is_forest", "#minecraft:is_taiga");
        pool("ars_nouveau/ars_tower", "ars_nouveau", "ars_nouveau/ars_tower");
        pool("ars_nouveau/forest_magic", "ars_nouveau", "ars_nouveau/forest_magic");
        pool("ars_nouveau/free_mutant_tree/tree", "ars_nouveau", "ars_nouveau/free_mutant_tree/tree_1", "ars_nouveau/free_mutant_tree/tree_2", "ars_nouveau/free_mutant_tree/tree_3", "ars_nouveau/free_mutant_tree/tree_4", "ars_nouveau/free_mutant_tree/tree_5", "ars_nouveau/free_mutant_tree/tree_6", "ars_nouveau/free_mutant_tree/tree_7", "ars_nouveau/free_mutant_tree/tree_8");
        pool("ars_nouveau/ice_nest", "ars_nouveau", "ars_nouveau/ice_nest");
        pool("ars_nouveau/magic_house", "ars_nouveau", "ars_nouveau/magic_house");
        pool("ars_nouveau/mutant_tree/start_pool", "ars_nouveau", "4*~ars_nouveau/mutant_tree/blue_mutant_tree", "4*~ars_nouveau/mutant_tree/green_mutant_tree", "4*~ars_nouveau/mutant_tree/large_mutant_trees", "4*~ars_nouveau/mutant_tree/mutant_tree", "4*~ars_nouveau/mutant_tree/purple_mutant_tree", "4*~ars_nouveau/mutant_tree/red_mutant_tree");
        pool("ars_nouveau/ritual", "ars_nouveau", "ars_nouveau/ritual");
        pool("ars_nouveau/tree_1", "ars_nouveau", "ars_nouveau/free_mutant_tree/tree_1");
        pool("ars_nouveau/wild_nest", "ars_nouveau", "ars_nouveau/wild_nest");
    }

    private void addArtifacts() {
        structure("artifacts/crimson_campfire", "artifacts", "artifacts/crimson_campfire", DECORATION, THIN, null, 64, 1, 116,
                63929967, 54, 26, "minecraft:crimson_forest");
        structure("artifacts/good_house", "artifacts", "artifacts/good_house", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                89689826, 54, 44, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("artifacts/lost_campfire", "artifacts", "artifacts/lost_campfire", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                50819352, 48, 32, "#minecraft:is_taiga");
        structure("artifacts/meteor", "artifacts", "artifacts/meteor", DECORATION, THIN, null, 64, 1, 116,
                93428425, 48, 38, "minecraft:end_highlands", "minecraft:end_midlands");
        structure("artifacts/start", "artifacts", "artifacts/start", UNDERGROUND, NONE, null, -30, 5, 128,
                88689826, 64, 44, "#minecraft:is_beach", "#minecraft:is_mountain", "#minecraft:is_hill", "#minecraft:is_taiga", "#minecraft:is_jungle", "#minecraft:is_forest", "minecraft:stony_shore", "minecraft:mushroom_fields", "minecraft:ice_spikes", "minecraft:windswept_savanna", "minecraft:desert", "minecraft:savanna", "minecraft:snowy_plains", "minecraft:plains", "minecraft:sunflower_plains", "minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:savanna_plateau", "minecraft:dripstone_caves", "minecraft:lush_caves");
        structure("artifacts/warped_campfire", "artifacts", "artifacts/warped_campfire", DECORATION, THIN, null, 64, 1, 116,
                54522002, 54, 26, "minecraft:warped_forest");
        pool("artifacts/catacombs/end", "artifacts", "3*artifacts/catacombs/bottom");
        pool("artifacts/catacombs/path", "artifacts", "3*artifacts/catacombs/hallway", "artifacts/catacombs/end");
        pool("artifacts/crimson_campfire", "artifacts", "artifacts/crimson_campfire");
        pool("artifacts/good_house", "artifacts", "artifacts/good_house");
        pool("artifacts/lost_campfire", "artifacts", "artifacts/lost_campfire");
        pool("artifacts/meteor", "artifacts", "artifacts/meteor");
        pool("artifacts/start", "artifacts", "artifacts/catacombs/start");
        pool("artifacts/warped_campfire", "artifacts", "artifacts/warped_campfire");
    }

    private void addBiomesoplenty() {
        structure("biomesoplenty/blood_sphare", "biomesoplenty", "biomesoplenty/blood_sphare", UNDERGROUND, NONE, null, -30, 1, 128,
                20645319, 74, 54, "#minecraft:is_beach", "#minecraft:is_mountain", "#minecraft:is_hill", "#minecraft:is_taiga", "#minecraft:is_jungle", "#minecraft:is_forest", "minecraft:stony_shore", "minecraft:mushroom_fields", "minecraft:ice_spikes", "minecraft:windswept_savanna", "minecraft:desert", "minecraft:savanna", "minecraft:snowy_plains", "minecraft:plains", "minecraft:sunflower_plains", "minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:savanna_plateau", "minecraft:dripstone_caves", "minecraft:lush_caves");
        structure("biomesoplenty/bramble_house", "biomesoplenty", "biomesoplenty/bramble_house", DECORATION, THIN, null, 64, 1, 116,
                62829690, 62, 48, "?biomesoplenty:undergrowth");
        structure("biomesoplenty/large_glow_mushroom", "biomesoplenty", "biomesoplenty/large_glow_mushroom", UNDERGROUND, NONE, null, -30, 1, 128,
                15672370, 52, 44, "?biomesoplenty:glowing_grotto");
        structure("biomesoplenty/large_rose_crystal", "biomesoplenty", "biomesoplenty/large_rose_crystal", DECORATION, THIN, null, 64, 1, 116,
                55729833, 74, 56, "?biomesoplenty:crystalline_chasm");
        structure("biomesoplenty/main", "biomesoplenty", "biomesoplenty/main", SURFACE, THIN, SURFACE_HEIGHT, 1, 1, 116,
                20645319, 74, 54, "#minecraft:is_beach", "#minecraft:is_mountain", "#minecraft:is_hill", "#minecraft:is_taiga", "#minecraft:is_jungle", "#minecraft:is_forest", "minecraft:stony_shore", "minecraft:mushroom_fields", "minecraft:ice_spikes", "minecraft:windswept_savanna", "minecraft:desert", "minecraft:savanna", "minecraft:snowy_plains", "minecraft:plains", "minecraft:sunflower_plains", "minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:savanna_plateau");
        structure("biomesoplenty/mini_spider_nest", "biomesoplenty", "biomesoplenty/mini_spider_nest", UNDERGROUND, NONE, null, -30, 1, 128,
                62649837, 64, 54, "#minecraft:is_beach", "#minecraft:is_mountain", "#minecraft:is_hill", "#minecraft:is_taiga", "#minecraft:is_jungle", "#minecraft:is_forest", "minecraft:stony_shore", "minecraft:mushroom_fields", "minecraft:ice_spikes", "minecraft:windswept_savanna", "minecraft:desert", "minecraft:savanna", "minecraft:snowy_plains", "minecraft:plains", "minecraft:sunflower_plains", "minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:savanna_plateau", "minecraft:dripstone_caves", "minecraft:lush_caves");
        pool("biomesoplenty/blood_sphare", "biomesoplenty", "biomesoplenty/blood_sphare");
        pool("biomesoplenty/bramble_house", "biomesoplenty", "biomesoplenty/bramble_house");
        pool("biomesoplenty/large_glow_mushroom", "biomesoplenty", "biomesoplenty/large_glow_mushroom");
        pool("biomesoplenty/large_rose_crystal", "biomesoplenty", "biomesoplenty/large_rose_crystal");
        pool("biomesoplenty/main", "biomesoplenty", "biomesoplenty/museum/main");
        pool("biomesoplenty/mini_spider_nest", "biomesoplenty", "biomesoplenty/mini_spider_nest");
        pool("biomesoplenty/museum/big_pedestal", "biomesoplenty", "biomesoplenty/museum/big_pedestal/pedestal_1", "biomesoplenty/museum/big_pedestal/pedestal_2", "biomesoplenty/museum/big_pedestal/pedestal_3", "biomesoplenty/museum/big_pedestal/pedestal_4");
        pool("biomesoplenty/museum/middle_pedestal", "biomesoplenty", "biomesoplenty/museum/middle_pedestal/pedestal_1", "biomesoplenty/museum/middle_pedestal/pedestal_2", "biomesoplenty/museum/middle_pedestal/pedestal_3", "biomesoplenty/museum/middle_pedestal/pedestal_4");
        pool("biomesoplenty/museum/small_pedestal", "biomesoplenty", "biomesoplenty/museum/small_pedestal/pedestal_1", "biomesoplenty/museum/small_pedestal/pedestal_2", "biomesoplenty/museum/small_pedestal/pedestal_3", "biomesoplenty/museum/small_pedestal/pedestal_4", "biomesoplenty/museum/small_pedestal/pedestal_5", "biomesoplenty/museum/small_pedestal/pedestal_6", "biomesoplenty/museum/small_pedestal/pedestal_7", "biomesoplenty/museum/small_pedestal/pedestal_8", "biomesoplenty/museum/small_pedestal/pedestal_9", "biomesoplenty/museum/small_pedestal/pedestal_10", "biomesoplenty/museum/small_pedestal/pedestal_11", "biomesoplenty/museum/small_pedestal/pedestal_12");
    }

    private void addBiomeswevegone() {
        structure("biomeswevegone/colorful_box", "biomeswevegone", "biomeswevegone/colorful_box", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                66161576, 120, 110, "#minecraft:is_forest");
        structure("biomeswevegone/colorful_house", "biomeswevegone", "biomeswevegone/colorful_house", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                20614131, 110, 100, "minecraft:swamp");
        structure("biomeswevegone/oddion_cage", "biomeswevegone", "biomeswevegone/oddion_cage", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                47230650, 100, 80, "minecraft:plains");
        pool("biomeswevegone/colorful_box", "biomeswevegone", "biomeswevegone/colorful_box");
        pool("biomeswevegone/colorful_house", "biomeswevegone", "biomeswevegone/colorful_house");
        pool("biomeswevegone/oddion_cage", "biomeswevegone", "biomeswevegone/oddion_cage");
    }

    private void addBotania() {
        structure("botania/botania_house", "botania", "botania/botania_house", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                38555507, 53, 42, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("botania/mana_pool", "botania", "botania/mana_pool/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                85060191, 65, 55, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("botania/mini_sapling", "botania", "botania/mini_sapling", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                60020961, 72, 65, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        pool("botania/botania_house", "botania", "botania/botania_house");
        pool("botania/mana_pool/start_pool", "botania", "4*~botania/mana_pool/mana_pool", "4*~botania/mana_pool/water_mana_pool", "4*~botania/mana_pool/wood_mana_pool");
        pool("botania/mini_sapling", "botania", "botania/mini_sapling");
    }

    private void addCreate() {
        structure("create/carousel", "create", "create/carousel", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                40617403, 56, 48, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("create/dark_factory", "create", "create/dark_factory/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                46528344, 202, 192, "minecraft:snowy_plains", "#minecraft:is_taiga");
        structure("create/depot_train", "create", "create/depot_train/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                72816119, 192, 184, "minecraft:savanna", "minecraft:swamp", "minecraft:mangrove_swamp");
        structure("create/factory_andesite", "create", "create/factory_andesite/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                98385888, 202, 192, "minecraft:desert");
        structure("create/factory_gold", "create", "create/factory_gold/start_pool", SURFACE, BOX, SURFACE_HEIGHT, 0, 1, 116,
                73237311, 202, 192, "#minecraft:is_badlands");
        structure("create/factory_iron", "create", "create/factory_iron/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                87458245, 192, 184, "#minecraft:is_forest", "minecraft:plains", "minecraft:sunflower_plains");
        structure("create/factory_steam", "create", "create/factory_steam/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                22389950, 158, 137, "#minecraft:is_forest", "minecraft:plains", "minecraft:sunflower_plains");
        structure("create/life_monument", "create", "create/life_monument", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                89209484, 74, 64, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("create/pink1", "create", "create/pink1", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                22833785, 112, 96, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("create/sawmill", "create", "create/sawmill", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                33230008, 86, 78, "minecraft:forest", "minecraft:flower_forest");
        structure("create/the_well", "create", "create/the_well", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                94539321, 67, 60, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("create/tool_shelfs", "create", "create/tool_shelfs", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                32938140, 54, 48, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("create/tower_elevator", "create", "create/tower_elevator", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                53696947, 76, 72, "#minecraft:is_forest", "minecraft:plains");
        pool("create/carousel", "create", "create/carousel");
        pool("create/dark_factory/start_pool", "create", "4*create/dark_factory/dark_factory", "4*~create/dark_factory/dark_factory_crush", "4*~create/dark_factory/dark_factory_crush_half", "4*create/dark_factory/dark_factory_lost", "4*~create/dark_factory/dark_factory_lost_crush");
        pool("create/depot_train/depot_train_bottom", "create", "create/depot_train/depot_train_bottom");
        pool("create/depot_train/start_pool", "create", "4*create/depot_train/depot", "4*create/depot_train/depot_train", "4*~create/depot_train/depot_train_crush", "4*create/depot_train/depot_without_cart", "4*create/depot_train/depot_without_train");
        pool("create/factory_andesite/factory_andesite_bottom", "create", "create/factory_andesite/factory_andesite_bottom");
        pool("create/factory_andesite/start_pool", "create", "4*create/factory_andesite/factory_andesite", "4*~create/factory_andesite/factory_andesite_crash", "4*~create/factory_andesite/factory_andesite_crush_half", "4*~create/factory_andesite/lost_factory_andesite", "4*~create/factory_andesite/lost_factory_andesite_crush");
        pool("create/factory_gold/factory_gold_bottom", "create", "create/factory_gold/factory_gold_bottom");
        pool("create/factory_gold/factory_gold_mills_bottom", "create", "create/factory_gold/factory_gold_mills_bottom");
        pool("create/factory_gold/factory_gold_without_mills", "create", "create/factory_gold/factory_gold_without_mills");
        pool("create/factory_gold/start_pool", "create", "4*create/factory_gold/factory_gold", "4*~create/factory_gold/factory_gold_crush", "4*~create/factory_gold/factory_gold_half", "4*create/factory_gold/factory_gold_mills", "4*create/factory_gold/factory_gold_without_mills");
        pool("create/factory_iron/start_pool", "create", "4*create/factory_iron/factory_iron", "4*~create/factory_iron/factory_iron_crushed", "4*~create/factory_iron/factory_iron_lost");
        pool("create/factory_steam/start_pool", "create", "4*~create/factory_steam/crushed_lost_factory", "4*create/factory_steam/factory_steam", "4*~create/factory_steam/factory_steam_destroy", "4*create/factory_steam/factory_steam_steam", "4*~create/factory_steam/lost_factory");
        pool("create/life_monument", "create", "create/life_monument");
        pool("create/pink1", "create", "create/pink1");
        pool("create/sawmill", "create", "create/sawmill");
        pool("create/the_well", "create", "create/the_well");
        pool("create/tool_shelfs", "create", "create/tool_shelfs");
        pool("create/tower_elevator", "create", "create/tower_elevator");
    }

    private void addEpicfight() {
        structure("epicfight/lost_tower", "epicfight", "epicfight/lost_tower", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                31426562, 108, 90, "#minecraft:is_taiga", "minecraft:snowy_plains");
        pool("epicfight/lost_tower", "epicfight", "epicfight/lost_tower");
    }

    private void addIceandfire() {
        structure("iceandfire/hunter_fire_dragon", "iceandfire", "iceandfire/hunter_fire_dragon", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                88648278, 220, 200, "minecraft:plains", "minecraft:sunflower_plains");
        structure("iceandfire/hunter_ice_dragon", "iceandfire", "iceandfire/hunter_ice_dragon", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                17048881, 220, 200, "#minecraft:is_taiga", "minecraft:snowy_plains");
        structure("iceandfire/hunter_light_dragon", "iceandfire", "iceandfire/hunter_light_dragon", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                56032939, 220, 200, "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("iceandfire/hunter_myrmex", "iceandfire", "iceandfire/hunter_myrmex", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                75278541, 220, 200, "minecraft:desert");
        structure("iceandfire/hunter_pixie", "iceandfire", "iceandfire/hunter_pixie", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                70631710, 220, 200, "minecraft:dark_forest");
        structure("iceandfire/large_island", "iceandfire", "iceandfire/large_island", SURFACE, NONE, SURFACE_HEIGHT, 62, 1, 128,
                30622441, 170, 150, "#minecraft:is_ocean");
        structure("iceandfire/nest_amphithere", "iceandfire", "iceandfire/nest_amphithere", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                14988670, 94, 84, "#minecraft:is_jungle");
        structure("iceandfire/nest_fire_dragon", "iceandfire", "iceandfire/nest_fire_dragon/start_pool", SURFACE, BOX, SURFACE_HEIGHT, 0, 1, 116,
                24980615, 200, 190, "minecraft:plains", "minecraft:sunflower_plains");
        structure("iceandfire/nest_ice_dragon", "iceandfire", "iceandfire/nest_ice_dragon/start_pool", SURFACE, BOX, SURFACE_HEIGHT, 0, 1, 116,
                45527196, 200, 190, "#minecraft:is_taiga", "minecraft:snowy_plains");
        structure("iceandfire/nest_light_dragon", "iceandfire", "iceandfire/nest_light_dragon/start_pool", SURFACE, BOX, SURFACE_HEIGHT, 0, 1, 116,
                46112221, 200, 190, "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("iceandfire/nest_sea", "iceandfire", "iceandfire/nest_sea", SURFACE, NONE, OCEAN_FLOOR, 1, 1, 128,
                71014398, 150, 120, "#minecraft:is_deep_ocean");
        structure("iceandfire/nexus", "iceandfire", "iceandfire/nexus", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                26213020, 210, 200, "minecraft:mushroom_fields");
        structure("iceandfire/part_1", "iceandfire", "iceandfire/part_1", SURFACE, THIN, SURFACE_HEIGHT, -3, 3, 116,
                66248278, 210, 190, "minecraft:plains", "minecraft:sunflower_plains");
        pool("iceandfire/hunter_fire_dragon", "iceandfire", "iceandfire/hunter_fire_dragon");
        pool("iceandfire/hunter_ice_dragon", "iceandfire", "iceandfire/hunter_ice_dragon");
        pool("iceandfire/hunter_light_dragon", "iceandfire", "iceandfire/hunter_light_dragon");
        pool("iceandfire/hunter_myrmex", "iceandfire", "iceandfire/hunter_myrmex");
        pool("iceandfire/hunter_pixie", "iceandfire", "iceandfire/hunter_pixie");
        pool("iceandfire/large_island", "iceandfire", "iceandfire/large_island");
        pool("iceandfire/nest_amphithere", "iceandfire", "iceandfire/nest_amphithere");
        pool("iceandfire/nest_fire_dragon/start_pool", "iceandfire", "4*~iceandfire/nest_fire_dragon/nest_fire_dragon", "4*~iceandfire/nest_fire_dragon/nest_fire_dragon_egg", "4*~iceandfire/nest_fire_dragon/nest_fire_dragon_full", "4*~iceandfire/nest_fire_dragon/nest_fire_dragon_in", "4*~iceandfire/nest_fire_dragon/nest_fire_dragon_in_full");
        pool("iceandfire/nest_ice_dragon/start_pool", "iceandfire", "4*~iceandfire/nest_ice_dragon/nest_ice_dragon", "4*~iceandfire/nest_ice_dragon/nest_ice_dragon_egg", "4*~iceandfire/nest_ice_dragon/nest_ice_dragon_full", "4*~iceandfire/nest_ice_dragon/nest_ice_dragon_in", "4*~iceandfire/nest_ice_dragon/nest_ice_dragon_in_full");
        pool("iceandfire/nest_light_dragon/start_pool", "iceandfire", "4*~iceandfire/nest_light_dragon/nest_light_dragon", "4*~iceandfire/nest_light_dragon/nest_light_dragon_egg", "4*~iceandfire/nest_light_dragon/nest_light_dragon_full", "4*~iceandfire/nest_light_dragon/nest_light_dragon_in", "4*~iceandfire/nest_light_dragon/nest_light_dragon_in_full");
        pool("iceandfire/nest_sea", "iceandfire", "iceandfire/nest_sea");
        pool("iceandfire/nexus", "iceandfire", "iceandfire/nexus");
        pool("iceandfire/part_1", "iceandfire", "iceandfire/volcano/part_1");
        pool("iceandfire/volcano/part_1", "iceandfire", "iceandfire/volcano/part_3");
        pool("iceandfire/volcano/part_2", "iceandfire", "iceandfire/volcano/part_2");
        pool("iceandfire/volcano/part_3", "iceandfire", "iceandfire/volcano/part_4");
    }

    private void addImmersiveengineering() {
        structure("immersiveengineering/advanced_energy_post", "immersiveengineering", "immersiveengineering/advanced_energy_post", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                39588031, 74, 54, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains");
        structure("immersiveengineering/energy_post", "immersiveengineering", "immersiveengineering/energy_post", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                34350567, 54, 40, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains");
        pool("immersiveengineering/advanced_energy_post", "immersiveengineering", "immersiveengineering/advanced_energy_post");
        pool("immersiveengineering/energy_post", "immersiveengineering", "immersiveengineering/energy_post");
    }

    private void addIronsSpellbooks() {
        structure("irons_spellbooks/bamboo_holy", "irons_spellbooks", "irons_spellbooks/bamboo_holy", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                31166757, 87, 72, "minecraft:bamboo_jungle");
        structure("irons_spellbooks/bamboo_magic_tower", "irons_spellbooks", "irons_spellbooks/bamboo_magic_tower", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                53349609, 75, 65, "minecraft:bamboo_jungle");
        structure("irons_spellbooks/fire_mud", "irons_spellbooks", "irons_spellbooks/fire_mud", SURFACE, BOX, SURFACE_HEIGHT, 0, 1, 116,
                18256371, 64, 32, "minecraft:swamp");
        structure("irons_spellbooks/only_tower", "irons_spellbooks", "irons_spellbooks/only_tower", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                91848947, 112, 98, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("irons_spellbooks/swamp_village_house_statue", "irons_spellbooks", "irons_spellbooks/swamp_village_house_statue", SURFACE, THIN, SURFACE_HEIGHT, 0, 5, 116,
                33059162, 54, 44, "minecraft:mangrove_swamp");
        pool("irons_spellbooks/bamboo_holy", "irons_spellbooks", "irons_spellbooks/bamboo_holy");
        pool("irons_spellbooks/bamboo_magic_tower", "irons_spellbooks", "irons_spellbooks/bamboo_magic_tower");
        pool("irons_spellbooks/fire_mud", "irons_spellbooks", "irons_spellbooks/fire_mud");
        pool("irons_spellbooks/fire_mud/fire_mud_bottom", "irons_spellbooks", "irons_spellbooks/fire_mud_bottom");
        pool("irons_spellbooks/magic_swamp_village/swamp_village_additional", "irons_spellbooks", "3*irons_spellbooks/magic_swamp_village/swamp_village_house_cartograophy", "2*irons_spellbooks/magic_swamp_village/swamp_village_house_cook", "2*irons_spellbooks/magic_swamp_village/swamp_village_house_cook_1", "3*irons_spellbooks/magic_swamp_village/swamp_village_house_grindstone", "2*irons_spellbooks/magic_swamp_village/swamp_village_house_loom", "irons_spellbooks/magic_swamp_village/swamp_village_house_magic");
        pool("irons_spellbooks/magic_swamp_village/swamp_village_street", "irons_spellbooks", "irons_spellbooks/magic_swamp_village/swamp_village_street/path_1", "irons_spellbooks/magic_swamp_village/swamp_village_street/path_2", "irons_spellbooks/magic_swamp_village/swamp_village_street/path_3", "irons_spellbooks/magic_swamp_village/swamp_village_street/path_4", "irons_spellbooks/magic_swamp_village/swamp_village_street/path_5");
        pool("irons_spellbooks/only_tower", "irons_spellbooks", "irons_spellbooks/only_tower");
        pool("irons_spellbooks/swamp_village_house_statue", "irons_spellbooks", "irons_spellbooks/magic_swamp_village/swamp_village_house_statue");
    }

    private void addMowziesmobs() {
        structure("mowziesmobs/camp", "mowziesmobs", "mowziesmobs/camp", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                36375841, 97, 80, "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("mowziesmobs/garden", "mowziesmobs", "mowziesmobs/garden", SURFACE, THIN, SURFACE_HEIGHT, 0, 5, 116,
                51375841, 107, 80, "#minecraft:is_jungle");
        structure("mowziesmobs/naga_nest", "mowziesmobs", "mowziesmobs/naga_nest", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                67957097, 70, 60, "minecraft:stony_shore");
        structure("mowziesmobs/peace", "mowziesmobs", "mowziesmobs/peace", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                49562151, 127, 107, "#minecraft:is_mountain");
        pool("mowziesmobs/camp", "mowziesmobs", "mowziesmobs/camp");
        pool("mowziesmobs/garden", "mowziesmobs", "mowziesmobs/garden");
        pool("mowziesmobs/naga_nest", "mowziesmobs", "mowziesmobs/naga_nest");
        pool("mowziesmobs/peace", "mowziesmobs", "mowziesmobs/peace");
    }

    private void addNaturalist() {
        structure("naturalist/box", "naturalist", "naturalist/box", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                79914937, 77, 70, "minecraft:plains", "#minecraft:is_forest", "minecraft:snowy_plains");
        structure("naturalist/egg_sand", "naturalist", "naturalist/egg_sand", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                12138767, 90, 80, "#minecraft:is_beach");
        structure("naturalist/mini_zoo", "naturalist", "naturalist/mini_zoo", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                64566338, 137, 120, "minecraft:plains", "#minecraft:is_forest");
        structure("naturalist/more_box", "naturalist", "naturalist/more_box", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                21796574, 120, 100, "minecraft:plains", "#minecraft:is_forest", "minecraft:snowy_plains");
        structure("naturalist/teddy", "naturalist", "naturalist/teddy", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                66651817, 100, 90, "minecraft:plains");
        pool("naturalist/box", "naturalist", "naturalist/box");
        pool("naturalist/egg_sand", "naturalist", "naturalist/egg_sand");
        pool("naturalist/mini_zoo", "naturalist", "naturalist/mini_zoo");
        pool("naturalist/more_box", "naturalist", "naturalist/more_box");
        pool("naturalist/teddy", "naturalist", "naturalist/teddy");
    }

    private void addQuark() {
        structure("quark/heart", "quark", "quark/heart", UNDERGROUND, NONE, null, -30, 1, 128,
                21892571, 56, 45, "minecraft:lush_caves", "minecraft:dripstone_caves", "minecraft:deep_dark");
        structure("quark/lost_honey", "quark", "quark/lost_honey", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                27752923, 74, 62, "#minecraft:is_forest", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("quark/market_10", "quark", "quark/market_10", SURFACE, THIN, SURFACE_HEIGHT, 0, 7, 116,
                47752923, 82, 72, "#minecraft:is_forest", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        structure("quark/mud_parkour", "quark", "quark/mud_parkour", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                74525613, 64, 50, "minecraft:swamp", "minecraft:mangrove_swamp");
        structure("quark/rainbow_corundum", "quark", "quark/rainbow_corundum", UNDERGROUND, NONE, null, -30, 1, 128,
                80593114, 94, 80, "minecraft:lush_caves", "minecraft:dripstone_caves", "minecraft:deep_dark");
        structure("quark/white_aqva", "quark", "quark/white_aqva", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                70354818, 73, 62, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        pool("quark/heart", "quark", "quark/heart");
        pool("quark/lost_honey", "quark", "quark/lost_honey");
        pool("quark/market/additional", "quark", "quark/market/market_1", "quark/market/market_2", "quark/market/market_3", "quark/market/market_4", "quark/market/market_5", "quark/market/market_6", "quark/market/market_7", "quark/market/market_8", "quark/market/market_9");
        pool("quark/market/street", "quark", "~quark/market/street/path_1", "~quark/market/street/path_2", "~quark/market/street/path_3", "~quark/market/street/path_4", "~quark/market/street/path_5");
        pool("quark/market_10", "quark", "quark/market/market_10");
        pool("quark/mud_parkour", "quark", "quark/mud_parkour");
        pool("quark/rainbow_corundum", "quark", "quark/rainbow_corundum");
        pool("quark/white_aqva", "quark", "quark/white_aqva");
    }

    private void addTconstruct() {
        structure("tconstruct/smelting", "hephaestus", "tconstruct/smelting/start_pool", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                10965368, 72, 48, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna");
        pool("tconstruct/smelting/start_pool", "hephaestus", "4*~tconstruct/smelting/smelting_camp", "4*~tconstruct/smelting/smelting_furnace", "4*~tconstruct/smelting/smelting_furnace_upgrade", "4*~tconstruct/smelting/smelting_house", "4*~tconstruct/smelting/smelting_quartz");
    }

    private void addTwilightforest() {
        structure("twilightforest/dark_herobrine", "twilightforest", "twilightforest/dark_herobrine", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                87343907, 84, 74, "?twilightforest:dark_forest", "?twilightforest:dark_forest_center");
        structure("twilightforest/enchant_forest", "twilightforest", "twilightforest/enchant_forest", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                31122180, 94, 88, "?twilightforest:dense_forest", "?twilightforest:forest", "?twilightforest:snowy_forest", "?twilightforest:firefly_forest");
        structure("twilightforest/on_trees", "twilightforest", "twilightforest/on_trees", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                56990352, 77, 67, "?twilightforest:dense_forest", "?twilightforest:forest", "?twilightforest:mushroom_forest");
        structure("twilightforest/portal", "twilightforest", "twilightforest/portal", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                44408716, 98, 84, "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:desert", "minecraft:plains", "minecraft:snowy_plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna", "?twilightforest:clearing", "?twilightforest:dense_forest", "?twilightforest:dense_mushroom_forest", "?twilightforest:firefly_forest", "?twilightforest:forest", "?twilightforest:mushroom_forest", "?twilightforest:oak_savannah", "?twilightforest:spooky_forest", "?twilightforest:enchanted_forest", "?twilightforest:dense_mushroom_forest", "?twilightforest:lake", "?twilightforest:stream", "?twilightforest:underground", "?twilightforest:swamp", "?twilightforest:fire_swamp", "?twilightforest:dark_forest", "?twilightforest:dark_forest_center", "?twilightforest:snowy_forest", "?twilightforest:glacier", "?twilightforest:highlands", "?twilightforest:thornlands", "?twilightforest:final_plateau");
        structure("twilightforest/tree_tw", "twilightforest", "twilightforest/tree_tw", SURFACE, THIN, SURFACE_HEIGHT, 0, 1, 116,
                30831739, 74, 68, "?twilightforest:dense_forest", "?twilightforest:forest", "?twilightforest:firefly_forest");
        pool("twilightforest/dark_herobrine", "twilightforest", "twilightforest/dark_herobrine");
        pool("twilightforest/enchant_forest", "twilightforest", "twilightforest/enchant_forest");
        pool("twilightforest/on_trees", "twilightforest", "twilightforest/on_trees");
        pool("twilightforest/portal", "twilightforest", "twilightforest/portal");
        pool("twilightforest/tree_tw", "twilightforest", "twilightforest/tree_tw");
    }
}
