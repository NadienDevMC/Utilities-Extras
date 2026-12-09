package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.block.AdvancedRepeaterBlock;
import nadiendev.utilitiesextras.extras.block.TradingPostBlock;
import nadiendev.utilitiesextras.extras.block.VaporizerBlock;
import nadiendev.utilitiesextras.extras.block.VaporizerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExtrasBlocks {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(UtilitiesExtras.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UtilitiesExtras.MOD_ID);

    public static final DeferredBlock<TradingPostBlock> TRADING_POST = BLOCKS.registerBlock("trading_post",
            TradingPostBlock::new, BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD));

    public static final DeferredBlock<AdvancedRepeaterBlock> ADVANCED_REPEATER = BLOCKS.registerBlock(
            "advanced_repeater", AdvancedRepeaterBlock::new, BlockBehaviour.Properties.of()
                    .instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<VaporizerBlock> POTION_VAPORIZER = BLOCKS.registerBlock("potion_vaporizer",
            VaporizerBlock::new, BlockBehaviour.Properties.of().strength(2.0F, 6.0F).sound(SoundType.STONE));

    public static final DeferredBlock<Block> RAIN_MUFFLER = BLOCKS.registerBlock("rain_muffler",
            Block::new, BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.WOOL));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaporizerBlockEntity>> VAPORIZER_ENTITY =
            BLOCK_ENTITIES.register("potion_vaporizer",
                    () -> BlockEntityType.Builder.of(VaporizerBlockEntity::new, POTION_VAPORIZER.get()).build(null));

    private ExtrasBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
