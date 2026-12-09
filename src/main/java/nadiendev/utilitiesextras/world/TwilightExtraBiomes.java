package nadiendev.utilitiesextras.world;

import com.mojang.logging.LogUtils;
import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FeatureSorter;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Reparte por el Bosque Crepuscular los biomas de la etiqueta biomegentw-whitelist. */
public final class TwilightExtraBiomes {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** Solo se sustituyen bosques corrientes: los biomas de jefes y el subsuelo no se tocan. */
    private static final Set<String> REPLACEABLE = Set.of(
            "twilightforest:forest", "twilightforest:dense_forest", "twilightforest:oak_savannah",
            "twilightforest:firefly_forest", "twilightforest:mushroom_forest",
            "twilightforest:clearing");

    private TwilightExtraBiomes() {
    }

    public static List<Holder<Biome>> collect(List<Holder<Biome>> twilight) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return List.of();
        }
        Registry<Biome> registry = server.registryAccess().registryOrThrow(Registries.BIOME);
        List<Holder<Biome>> all = new ArrayList<>(twilight);
        List<Holder<Biome>> extras = new ArrayList<>();
        registry.getTagOrEmpty(ContentTags.TWILIGHT_BIOMES_WHITELIST).forEach(biome -> {
            if (biome.is(ContentTags.TWILIGHT_BIOMES_BLACKLIST) || all.contains(biome)) {
                return;
            }
            all.add(biome);
            try {
                // Un orden de decoración incompatible haría fallar la generación del mundo.
                FeatureSorter.buildFeaturesPerStep(all, holder -> holder.value().getGenerationSettings().features(), true);
                extras.add(biome);
            } catch (IllegalStateException exception) {
                all.remove(biome);
                LOGGER.warn("Bioma {} no añadido al Bosque Crepuscular: {}",
                        biome.getRegisteredName(), exception.getMessage());
            }
        });
        return extras;
    }

    /** Coordenadas en cuartos de bloque, como las de la fuente de biomas. */
    public static Holder<Biome> pick(Holder<Biome> original, List<Holder<Biome>> extras, int x, int z) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (extras.isEmpty() || server == null || !REPLACEABLE.contains(original.getRegisteredName())) {
            return original;
        }
        int size = WorldServerConfig.TWILIGHT_EXTRA_BIOME_SIZE.get() / 4;
        long seed = Mth.getSeed(Math.floorDiv(x, size), 0, Math.floorDiv(z, size))
                ^ server.getWorldData().worldGenOptions().seed();
        seed = (seed ^ (seed >>> 33)) * 0xff51afd7ed558ccdL;
        seed ^= seed >>> 33;
        if (Math.floorMod(seed, 1000) >= WorldServerConfig.TWILIGHT_EXTRA_BIOME_CHANCE.get() * 1000) {
            return original;
        }
        return extras.get(Math.floorMod(seed >>> 20, extras.size()));
    }
}
