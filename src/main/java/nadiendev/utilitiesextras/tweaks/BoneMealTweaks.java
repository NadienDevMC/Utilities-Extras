package nadiendev.utilitiesextras.tweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;

/** Polvo de hueso en plantas que vanilla no admite. */
public final class BoneMealTweaks {

    private static final int COLUMN_HEIGHT = 3;
    private static final int EXTRA_RANDOM_TICKS = 8;

    private BoneMealTweaks() {
    }

    static void register(IEventBus bus) {
        bus.addListener(BoneMealTweaks::onBonemeal);
    }

    private static void onBonemeal(BonemealEvent event) {
        if (event.isCanceled() || event.isValidBonemealTarget() || !TweaksConfig.BONE_MEAL.get()) {
            return;
        }
        if (grow(event.getLevel(), event.getPos(), event.getState())) {
            if (!event.getLevel().isClientSide) {
                event.getStack().shrink(1);
            }
            event.setSuccessful(true);
        }
    }

    /** Devuelve si el bloque admite polvo de hueso; solo modifica el mundo en el servidor. */
    private static boolean grow(Level level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block == Blocks.SUGAR_CANE) {
            return TweaksConfig.BONE_MEAL_SUGAR_CANE.get() && growColumn(level, pos, block);
        }
        if (block == Blocks.CACTUS) {
            return TweaksConfig.BONE_MEAL_CACTUS.get() && growColumn(level, pos, block);
        }
        if (block == Blocks.NETHER_WART) {
            int age = state.getValue(NetherWartBlock.AGE);
            if (!TweaksConfig.BONE_MEAL_NETHER_WART.get() || age >= NetherWartBlock.MAX_AGE) {
                return false;
            }
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(NetherWartBlock.AGE, age + 1), Block.UPDATE_CLIENTS);
            }
            return true;
        }
        if (block == Blocks.VINE) {
            return TweaksConfig.BONE_MEAL_VINES.get() && growVine(level, pos);
        }
        if (block == Blocks.LILY_PAD) {
            if (!TweaksConfig.BONE_MEAL_LILY_PAD.get()) {
                return false;
            }
            if (!level.isClientSide) {
                Block.popResource(level, pos, new ItemStack(Items.LILY_PAD));
            }
            return true;
        }
        if (block == Blocks.CHORUS_FLOWER) {
            if (!TweaksConfig.BONE_MEAL_CHORUS.get() || state.getValue(BlockStateProperties.AGE_5) >= 5
                    || !level.isEmptyBlock(pos.above())) {
                return false;
            }
            return randomTick(level, pos, 1);
        }
        if (TweaksConfig.BONE_MEAL_EXTRA.get().contains(BuiltInRegistries.BLOCK.getKey(block).toString())) {
            return state.isRandomlyTicking() && randomTick(level, pos, EXTRA_RANDOM_TICKS);
        }
        return false;
    }

    private static boolean growColumn(Level level, BlockPos pos, Block block) {
        BlockPos top = pos;
        while (level.getBlockState(top.above()).is(block)) {
            top = top.above();
        }
        int height = 1;
        while (level.getBlockState(top.below(height)).is(block)) {
            height++;
        }
        BlockPos target = top.above();
        BlockState placed = block.defaultBlockState();
        if (height >= COLUMN_HEIGHT || level.isOutsideBuildHeight(target) || !level.isEmptyBlock(target)
                || !placed.canSurvive(level, target)) {
            return false;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(target, placed);
        }
        return true;
    }

    private static boolean growVine(Level level, BlockPos pos) {
        BlockPos bottom = pos;
        while (level.getBlockState(bottom.below()).is(Blocks.VINE)) {
            bottom = bottom.below();
        }
        BlockPos target = bottom.below();
        if (level.isOutsideBuildHeight(target) || !level.isEmptyBlock(target)) {
            return false;
        }
        BlockState source = level.getBlockState(bottom);
        BlockState placed = Blocks.VINE.defaultBlockState();
        boolean attached = false;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (source.getValue(VineBlock.getPropertyForFace(direction))) {
                placed = placed.setValue(VineBlock.getPropertyForFace(direction), true);
                attached = true;
            }
        }
        if (attached && !level.isClientSide) {
            level.setBlock(target, placed, Block.UPDATE_CLIENTS);
        }
        return attached;
    }

    private static boolean randomTick(Level level, BlockPos pos, int times) {
        if (level instanceof ServerLevel server) {
            for (int i = 0; i < times; i++) {
                BlockState current = server.getBlockState(pos);
                if (!current.isRandomlyTicking()) {
                    break;
                }
                current.randomTick(server, pos, server.random);
            }
        }
        return true;
    }
}
