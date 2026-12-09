package nadiendev.utilitiesextras.datagen.providers;

import java.util.concurrent.CompletableFuture;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.world.AnvilDisenchanting;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class WorldBlockTagsProvider extends BlockTagsProvider {

    public WorldBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
            ExistingFileHelper existingFileHelper) {
        super(output, lookup, UtilitiesExtras.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(AnvilDisenchanting.BASE_BLOCKS).add(Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN);
    }

    @Override
    public String getName() {
        return "Utilities Extras World Block Tags";
    }
}
