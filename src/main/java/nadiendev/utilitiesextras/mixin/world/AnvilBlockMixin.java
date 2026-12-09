package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.AnvilDisenchanting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilBlock.class)
public abstract class AnvilBlockMixin {

    @Inject(method = "onLand", at = @At("TAIL"))
    private void utilitiesextras$disenchant(Level level, BlockPos pos, BlockState state, BlockState replaced,
            FallingBlockEntity entity, CallbackInfo ci) {
        AnvilDisenchanting.onAnvilLanded(level, pos);
    }

    @Inject(method = "onBrokenAfterFall", at = @At("TAIL"))
    private void utilitiesextras$disenchantOnBreak(Level level, BlockPos pos, FallingBlockEntity entity, CallbackInfo ci) {
        AnvilDisenchanting.onAnvilLanded(level, pos);
    }
}
