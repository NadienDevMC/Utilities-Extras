package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PortalProcessor;
import net.minecraft.world.level.block.Portal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Los portales teletransportan en el mismo instante en que se entra, sin la espera de vanilla. */
@Mixin(PortalProcessor.class)
public abstract class PortalProcessorMixin {

    @WrapOperation(method = "processPortalTeleportation", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Portal;getPortalTransitionTime(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)I"))
    private int utilitiesextras$instant(Portal portal, ServerLevel level, Entity entity, Operation<Integer> original) {
        return TweaksConfig.isOn(TweaksConfig.INSTANT_PORTALS) ? 0 : original.call(portal, level, entity);
    }
}
