package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.world.portal.EndFramePortalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorldBlocks {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(UtilitiesExtras.MOD_ID);

    public static final DeferredBlock<EndFramePortalBlock> END_FRAME_PORTAL = BLOCKS.registerBlock("end_frame_portal",
            EndFramePortalBlock::new, BlockBehaviour.Properties.of()
                    .noCollission()
                    .strength(-1.0F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 11)
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK));

    private WorldBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
