package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "appeng.core.AEConfig", remap = false)
public abstract class AeConfigMixin {

    @Inject(method = "getChannelMode", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void utilitiesextras$forceChannelMode(CallbackInfoReturnable<Object> cir) {
        Object mode = TweaksCompat.aeChannelMode(getClass().getClassLoader());
        if (mode != null) {
            cir.setReturnValue(mode);
        }
    }
}
