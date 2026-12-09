package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Las camas no explotan y guardan la reaparición en cualquier dimensión. */
@Mixin(BedBlock.class)
public abstract class BedBlockMixin {

    @Inject(method = "canSetSpawn", at = @At("HEAD"), cancellable = true)
    private static void utilitiesextras$bedsEverywhere(Level level, CallbackInfoReturnable<Boolean> cir) {
        if (WorldServerConfig.enabled(WorldServerConfig.BEDS_IN_ALL_DIMENSIONS)) {
            cir.setReturnValue(true);
        }
    }
}
