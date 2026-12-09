package nadiendev.utilitiesextras.world.ore;

import java.util.ArrayList;
import java.util.List;

/**
 * The veins the modpack added to the Twilight Forest through KubeJS. An entry only generates when
 * its configured (or placed) feature exists, that is, when its mod is installed.
 */
final class TwilightOreTable {

    /**
     * @param feature configured feature id, or placed feature id when {@code asPlaced}
     * @param count veins per chunk
     * @param rarity one chunk in {@code rarity} gets the veins
     */
    record Vein(String feature, int count, int rarity, boolean asPlaced) {
    }

    static final String CAVE_CEILING_FEATURE = "allthemodium:allthemodium_ore";

    static final List<Vein> VEINS = build();

    private TwilightOreTable() {
    }

    private static List<Vein> build() {
        List<Vein> veins = new ArrayList<>();
        for (String metal : List.of("aluminum", "tin")) {
            veins.add(count("alltheores:ore_" + metal, 4));
        }
        for (String metal : List.of("cinnabar", "fluorite", "lead", "nickel", "osmium", "salt", "silver", "zinc")) {
            veins.add(count("alltheores:ore_" + metal, 3));
        }
        veins.add(count("alltheores:ore_platinum", 1));
        veins.add(count("alltheores:ore_sulfur", 1));
        veins.add(rarity("alltheores:ore_iridium", 4));
        for (String gem : List.of("peridot", "ruby", "sapphire")) {
            veins.add(rarity("alltheores:ore_" + gem, 3));
        }
        veins.add(rarity("alltheores:ore_uranium", 2));

        veins.add(count("ae2cs:certus_quartz_ore", 18));
        veins.add(count("ae2cs:charged_certus_quartz_ore", 2));
        veins.add(count(CAVE_CEILING_FEATURE, 10));
        veins.add(rarity("create:striated_ores_overworld", 18));
        veins.add(count("fossils_origins:amber_ore", 7));
        veins.add(count("fossils_origins:fossil_ore", 10));
        veins.add(count("powah:dry_ice", 9));
        veins.add(count("powah:uraninite_ore", 6));
        veins.add(count("powah:uraninite_ore_dense", 3));
        veins.add(count("powah:uraninite_ore_poor", 8));
        veins.add(count("rftoolsbase:dimshard_overworld", 2));
        veins.add(rarity("spectrum:azurite_ore", 26));
        veins.add(count("spectrum:shimmerstone_ore", 9));
        veins.add(count("thaumaturge:ore_quartz", 18));
        veins.add(new Vein("thaumaturge:ore_amber", 1, 1, true));
        veins.add(new Vein("thaumaturge:crystals", 1, 1, true));
        veins.add(count("ultimatearmoury:nadienite_ore", 3));
        veins.add(count("ultimatearmoury:joanfoite_ore", 5));
        veins.add(count("ultimatearmoury:mushashite_ore", 8));
        veins.add(rarity("xycraft_world:ore_kivi", 2));
        for (String color : List.of("blue", "dark", "green", "light", "red")) {
            veins.add(count("xycraft_world:ore_xy_" + color, 2));
        }
        return List.copyOf(veins);
    }

    private static Vein count(String feature, int count) {
        return new Vein(feature, count, 1, false);
    }

    private static Vein rarity(String feature, int rarity) {
        return new Vein(feature, 1, rarity, false);
    }
}
