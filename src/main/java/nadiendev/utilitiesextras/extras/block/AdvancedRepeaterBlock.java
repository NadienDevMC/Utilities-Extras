package nadiendev.utilitiesextras.extras.block;

import com.mojang.serialization.MapCodec;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Repetidor con retardo de encendido y de apagado por separado. */
public class AdvancedRepeaterBlock extends DiodeBlock {

    public static final MapCodec<AdvancedRepeaterBlock> CODEC = simpleCodec(AdvancedRepeaterBlock::new);
    public static final IntegerProperty ON_DELAY = IntegerProperty.create("on_delay", 0, 7);
    public static final IntegerProperty OFF_DELAY = IntegerProperty.create("off_delay", 0, 7);

    private static final int[] TICKS = {2, 4, 8, 10, 20, 40, 100, 200};

    public AdvancedRepeaterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false).setValue(ON_DELAY, 0)
                .setValue(OFF_DELAY, 0));
    }

    @Override
    protected MapCodec<AdvancedRepeaterBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, ON_DELAY, OFF_DELAY);
    }

    @Override
    protected int getDelay(BlockState state) {
        return TICKS[state.getValue(state.getValue(POWERED) ? OFF_DELAY : ON_DELAY)];
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean powered = state.getValue(POWERED);
        boolean input = ExtrasFeature.ADVANCED_REPEATER.enabled() && shouldTurnOn(level, pos, state);
        if (powered && !input) {
            level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_CLIENTS);
        } else if (!powered) {
            BlockState on = state.setValue(POWERED, true);
            level.setBlock(pos, on, Block.UPDATE_CLIENTS);
            if (!input) {
                // Pulso más corto que el retardo: se mantiene el tiempo de apagado.
                level.scheduleTick(pos, this, getDelay(on));
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            BlockState next = state.cycle(player.isSecondaryUseActive() ? OFF_DELAY : ON_DELAY);
            level.setBlock(pos, next, Block.UPDATE_ALL);
            player.displayClientMessage(Component.translatable("message.utilitiesextras.repeater_delay",
                    TICKS[next.getValue(ON_DELAY)], TICKS[next.getValue(OFF_DELAY)]), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
