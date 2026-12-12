package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tras cruzar un portal la espera para volver a usarlo baja de 300 ticks a unos pocos. Mientras la
 * entidad siga dentro del portal el contador se renueva, así que no rebota al llegar.
 */
@Mixin(Entity.class)
public abstract class EntityPortalCooldownMixin {

    private static final int INSTANT_COOLDOWN = 3;

    @Inject(method = "getDimensionChangingDelay", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$shortCooldown(CallbackInfoReturnable<Integer> cir) {
        if (TweaksConfig.isOn(TweaksConfig.INSTANT_PORTALS)) {
            cir.setReturnValue(INSTANT_COOLDOWN);
        }
    }
}
