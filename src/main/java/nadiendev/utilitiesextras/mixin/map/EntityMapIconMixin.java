package nadiendev.utilitiesextras.mixin.map;

import nadiendev.utilitiesextras.map.MapClientConfig;
import nadiendev.utilitiesextras.map.client.CaveMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides entity icons of other layers while the cave layer is shown. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbchunks.client.mapicon.EntityMapIcon", remap = false)
public abstract class EntityMapIconMixin {

    @Shadow(remap = false)
    @Final
    private Entity entity;

    @Inject(method = "isVisible", remap = false, at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$otherLayer(CallbackInfoReturnable<Boolean> cir) {
        if (CaveMap.isActive() && !(entity instanceof Player) && MapClientConfig.ENTITIES_FOLLOW_LAYER.get()
                && !CaveMap.inLayer(entity.getY())) {
            cir.setReturnValue(false);
        }
    }
}
