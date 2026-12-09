package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CryingObsidianBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CryingObsidianBlock.class)
public abstract class CryingObsidianBlockMixin extends Block {

    private CryingObsidianBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isPortalFrame(BlockState state, BlockGetter level, BlockPos pos) {
        return WorldServerConfig.enabled(WorldServerConfig.CRYING_OBSIDIAN_PORTALS);
    }
}
