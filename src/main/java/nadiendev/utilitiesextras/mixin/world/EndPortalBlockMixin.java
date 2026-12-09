package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.WorldServerConfig;
import nadiendev.utilitiesextras.world.portal.PortalLinks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndPortalBlock.class)
public abstract class EndPortalBlockMixin {

    @Inject(method = "getPortalDestination", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$link(ServerLevel level, Entity entity, BlockPos pos,
            CallbackInfoReturnable<DimensionTransition> cir) {
        if (!(entity instanceof ServerPlayer player)
                || !WorldServerConfig.enabled(WorldServerConfig.END_PORTAL_LINK_FIX)) {
            return;
        }
        if (level.dimension() == Level.END) {
            PortalLinks.endReturnOrStronghold(player).ifPresent(cir::setReturnValue);
        } else {
            PortalLinks.rememberEndEntry(player, pos);
        }
    }
}
