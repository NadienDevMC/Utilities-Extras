package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.indexer.IndexerCompat;
import nadiendev.utilitiesextras.extras.indexer.IndexerNetwork;
import nadiendev.utilitiesextras.registry.ExtrasBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ExtrasBlockTagsProvider extends BlockTagsProvider {

    public ExtrasBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                   ExistingFileHelper helper) {
        super(output, registries, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ExtrasBlocks.POTION_VAPORIZER.get());
        tag(IndexerNetwork.INDEXERS).addOptional(IndexerCompat.BLOCK_ID);
        // Muestra la energía de la red al mirarlo, como el resto de máquinas con GP.
        tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath(IndexerCompat.EXCESSIVE, "render_gp_while_looking_at")))
                .addOptional(IndexerCompat.BLOCK_ID);
        // Opcionales: solo existen si está Excessive Utilities.
        for (String pipe : List.of("transfer_pipe", "item_transfer_node", "fluid_transfer_node", "energy_transfer_node",
                "item_retrieval_node", "fluid_retrieval_node", "energy_retrieval_node", "flat_transfer_node_items",
                "flat_transfer_node_fluids")) {
            tag(IndexerNetwork.PIPES)
                    .addOptional(ResourceLocation.fromNamespaceAndPath("excessive_utilities", pipe));
        }
        tag(BlockTags.MINEABLE_WITH_AXE).add(ExtrasBlocks.TRADING_POST.get());
    }

    @Override
    public String getName() {
        return "Utilities Extras Extras Block Tags";
    }
}
