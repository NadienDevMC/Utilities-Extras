package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El agua colocada por tanques y objetos de otros mods tampoco se evapora. */
@Mixin(value = FluidType.class, remap = false)
public abstract class FluidTypeMixin {

    @Inject(method = "isVaporizedOnPlacement", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$keepWater(Level level, BlockPos pos, FluidStack stack,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(FluidTags.WATER) && WorldServerConfig.enabled(WorldServerConfig.WATER_IN_ALL_DIMENSIONS)) {
            cir.setReturnValue(false);
        }
    }
}
