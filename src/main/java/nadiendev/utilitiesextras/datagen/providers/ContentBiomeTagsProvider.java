package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ContentBiomeTagsProvider extends BiomeTagsProvider {

    public ContentBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                    ExistingFileHelper helper) {
        super(output, registries, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Vacías a propósito: las rellena quien configura el modpack.
        tag(ContentTags.TWILIGHT_BIOMES_WHITELIST);
        tag(ContentTags.TWILIGHT_BIOMES_BLACKLIST);
        tag(ContentTags.CORAL_ZOMBIE_NAUTILUS).add(Biomes.WARM_OCEAN);
    }

    @Override
    public String getName() {
        return "Utilities Extras Content Biome Tags";
    }
}
