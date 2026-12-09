package nadiendev.utilitiesextras.world.portal;

import nadiendev.utilitiesextras.registry.WorldBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only exists so the portal can be drawn with the vanilla End portal effect. */
public class EndFramePortalBlockEntity extends BlockEntity {

    public EndFramePortalBlockEntity(BlockPos pos, BlockState state) {
        super(WorldBlockEntities.END_FRAME_PORTAL.get(), pos, state);
    }
}
