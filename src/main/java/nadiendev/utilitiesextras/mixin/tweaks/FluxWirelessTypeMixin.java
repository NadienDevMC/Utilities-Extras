package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sonar.fluxnetworks.api.network.WirelessType;

@Pseudo
@Mixin(value = WirelessType.class, remap = false)
public abstract class FluxWirelessTypeMixin {

    /** Flux devuelve siempre falso para el inventario principal: aquí se lee su bit como en los demás. */
    @Inject(method = "isActivated", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void utilitiesextras$mainInventory(int mode, CallbackInfoReturnable<Boolean> cir) {
        WirelessType type = (WirelessType) (Object) this;
        if (type == WirelessType.INVENTORY && TweaksConfig.isOn(TweaksConfig.FLUX_CHARGE_INVENTORY)) {
            cir.setReturnValue((mode >> type.ordinal() & 1) == 1);
        }
    }
}
