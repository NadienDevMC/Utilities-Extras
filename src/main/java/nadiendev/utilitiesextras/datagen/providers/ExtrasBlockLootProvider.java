package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.registry.ExtrasBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Set;

public class ExtrasBlockLootProvider extends BlockLootSubProvider {

    public ExtrasBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        getKnownBlocks().forEach(this::dropSelf);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(ExtrasBlocks.TRADING_POST.get(), 
                ExtrasBlocks.ADVANCED_REPEATER.get(), ExtrasBlocks.POTION_VAPORIZER.get(),
                ExtrasBlocks.RAIN_MUFFLER.get());
    }
}
