package nadiendev.utilitiesextras.extras.indexer;

import dev.aaronhowser.mods.excessive_utilities.handler.grid_power.GridPowerContribution;
import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/** Consumo de un indexador en la red de energía (GP) de Excessive Utilities, mientras esté cargado. */
final class IndexerPower implements GridPowerContribution {

    private final ServerLevel level;
    private final BlockPos pos;

    IndexerPower(ServerLevel level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    @Override
    public double getAmount() {
        return ExtrasConfig.INDEXER_GRID_POWER.get();
    }

    @Override
    public boolean isStillValid() {
        if (!ExtrasFeature.INDEXER.enabled() || getAmount() <= 0 || !level.isLoaded(pos)
                || !level.getBlockState(pos).is(IndexerNetwork.INDEXERS)) {
            return false;
        }
        IndexerState state = IndexerStorage.get(level).peek(pos);
        return state != null && state.uses(this);
    }

    @Override
    public ItemStack getDisplayStack() {
        return new ItemStack(level.getBlockState(pos).getBlock());
    }

    @Override
    public Component getDisplayName() {
        return level.getBlockState(pos).getBlock().getName();
    }

    @Override
    public Component getDisplayText() {
        return Component.translatable("gui.utilitiesextras.indexer_gp",
                String.format("%.2f", getAmount()), pos.getX(), pos.getY(), pos.getZ());
    }
}
