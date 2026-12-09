package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.portal.VerticalEndFrames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El marco del End vanilla puede ponerse en vertical, mirando al jugador. */
@Mixin(EndPortalFrameBlock.class)
public abstract class EndPortalFrameBlockMixin extends Block {

    private EndPortalFrameBlockMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void utilitiesextras$property(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(VerticalEndFrames.VERTICAL);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void utilitiesextras$flatByDefault(Properties properties, CallbackInfo ci) {
        registerDefaultState(defaultBlockState().setValue(VerticalEndFrames.VERTICAL, false));
    }

    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true)
    private void utilitiesextras$place(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        BlockState state = cir.getReturnValue();
        if (state != null && VerticalEndFrames.shouldStand(state, context.getLevel(), context.getClickedPos())) {
            cir.setReturnValue(state.setValue(VerticalEndFrames.VERTICAL, true));
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
                                     BlockPos pos, BlockPos facingPos) {
        if (!state.getValue(VerticalEndFrames.VERTICAL) && VerticalEndFrames.shouldStand(state, level, pos)) {
            return state.setValue(VerticalEndFrames.VERTICAL, true);
        }
        return state;
    }

    /**
     * La colisión sigue siendo el bloque entero: así la cara rehundida se ilumina con la luz de delante
     * y no con la de dentro del bloque (casi nula, los marcos se veían negros).
     */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(VerticalEndFrames.VERTICAL)
                ? Shapes.block()
                : super.getCollisionShape(state, level, pos, context);
    }

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$shape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context,
                                       CallbackInfoReturnable<VoxelShape> cir) {
        if (state.getValue(VerticalEndFrames.VERTICAL)) {
            // La forma real del modelo de pie (13/16, rehundido por el frente): con el bloque entero
            // el juego ocultaba las caras vecinas y se veía el vacío por el hueco.
            cir.setReturnValue(switch (state.getValue(EndPortalFrameBlock.FACING)) {
                case SOUTH -> Block.box(0, 0, 0, 16, 16, 13);
                case EAST -> Block.box(0, 0, 0, 13, 16, 16);
                case WEST -> Block.box(3, 0, 0, 16, 16, 16);
                default -> Block.box(0, 0, 3, 16, 16, 16);
            });
        }
    }
}
