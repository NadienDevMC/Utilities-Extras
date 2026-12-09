package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El portal del Nether se puede encender en cualquier dimensión. */
@Mixin(BaseFireBlock.class)
public abstract class BaseFireBlockMixin {

    @Inject(method = "inPortalDimension", at = @At("HEAD"), cancellable = true)
    private static void utilitiesextras$portalsEverywhere(Level level, CallbackInfoReturnable<Boolean> cir) {
        if (WorldServerConfig.enabled(WorldServerConfig.NETHER_PORTALS_EVERYWHERE)) {
            cir.setReturnValue(true);
        }
    }
}
