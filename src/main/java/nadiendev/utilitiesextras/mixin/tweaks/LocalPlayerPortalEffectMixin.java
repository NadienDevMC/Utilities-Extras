package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.PortalProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sin remolino, distorsión, velo morado ni sonido al estar dentro de un portal. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerPortalEffectMixin {

    @Shadow
    public float spinningEffectIntensity;
    @Shadow
    public float oSpinningEffectIntensity;

    @Inject(method = "handleConfusionTransitionEffect", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$noPortalAnimation(boolean useConfusion, CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        PortalProcessor process = player.portalProcess;
        if (useConfusion && process != null && process.isInsidePortalThisTick()
                && TweaksClientConfig.isOn(TweaksClientConfig.NO_PORTAL_ANIMATION)
                && !player.hasEffect(MobEffects.CONFUSION)) {
            process.setAsInsidePortalThisTick(false);
            oSpinningEffectIntensity = 0.0F;
            spinningEffectIntensity = 0.0F;
            ci.cancel();
        }
    }
}
