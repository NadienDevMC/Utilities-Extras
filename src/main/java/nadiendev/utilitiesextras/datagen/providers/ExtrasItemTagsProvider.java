package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.indexer.IndexerCompat;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/** Quita al indexador y al mando de Excessive Utilities la marca de "no implementado". */
public class ExtrasItemTagsProvider extends ItemTagsProvider {

    public ExtrasItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                  CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper helper) {
        super(output, registries, blockTags, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        TagKey<Item> notImplemented = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(IndexerCompat.EXCESSIVE, "not_yet_implemented"));
        tag(notImplemented).remove(IndexerCompat.BLOCK_ID, IndexerCompat.REMOTE_ID);
    }

    @Override
    public String getName() {
        return "Utilities Extras Extras Item Tags";
    }
}
