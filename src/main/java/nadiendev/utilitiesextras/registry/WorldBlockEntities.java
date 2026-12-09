package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.world.portal.EndFramePortalBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorldBlockEntities {

    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EndFramePortalBlockEntity>> END_FRAME_PORTAL =
            TYPES.register("end_frame_portal", () -> BlockEntityType.Builder
                    .of(EndFramePortalBlockEntity::new, WorldBlocks.END_FRAME_PORTAL.get())
                    .build(null));

    private WorldBlockEntities() {
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }
}
