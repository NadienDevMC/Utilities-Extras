package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.portal.PortalViewTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Avisa a la vista de portales en vivo de cada cambio de bloque del nivel. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelPortalViewMixin {

    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void utilitiesextras$portalViewChanged(BlockPos pos, BlockState oldState, BlockState newState, int flags,
                                                   CallbackInfo ci) {
        PortalViewTracker.onBlockChanged((ServerLevel) (Object) this, pos, oldState, newState);
    }
}
