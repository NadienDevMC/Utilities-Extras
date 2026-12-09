package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentDisc;
import nadiendev.utilitiesextras.registry.ContentEntities;
import nadiendev.utilitiesextras.registry.ContentSounds;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** Canciones de tocadiscos y aparición de los nautilus. */
public class ContentDatapackProvider extends DatapackBuiltinEntriesProvider {

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.JUKEBOX_SONG, context -> {
                for (ContentDisc disc : ContentDisc.values()) {
                    context.register(disc.song(), new JukeboxSong(ContentSounds.DISCS.get(disc),
                            Component.translatable("jukebox_song.utilitiesextras." + disc.id()),
                            disc.seconds(), disc.comparator()));
                }
            })
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, context -> {
                HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
                spawn(context, biomes, "nautilus_warm_oceans", 5, Biomes.OCEAN, Biomes.DEEP_OCEAN,
                        Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN);
                spawn(context, biomes, "nautilus_cold_oceans", 2, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN,
                        Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
            });

    @SafeVarargs
    private static void spawn(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, String name,
                              int weight, ResourceKey<Biome>... keys) {
        context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, UtilitiesExtras.id(name)),
                BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        HolderSet.direct(biomes::getOrThrow, keys),
                        new MobSpawnSettings.SpawnerData(ContentEntities.NAUTILUS.get(), weight, 1, 1)));
    }

    public ContentDatapackProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(UtilitiesExtras.MOD_ID));
    }

    @Override
    public String getName() {
        return "Utilities Extras Content Registries";
    }
}
