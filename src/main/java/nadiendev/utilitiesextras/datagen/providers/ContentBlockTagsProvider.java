package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ContentBlockTagsProvider extends BlockTagsProvider {

    public ContentBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                    ExistingFileHelper helper) {
        super(output, registries, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Vacío a propósito: los modpacks añaden aquí lo que no se deba acelerar.
        tag(ContentTags.TEMPORAL_BLACKLIST);
        tag(ContentTags.TEMPORAL_WHITELIST);
    }

    @Override
    public String getName() {
        return "Utilities Extras Content Block Tags";
    }
}
