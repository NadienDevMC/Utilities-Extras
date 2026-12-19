package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksCommonConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ad Astra only lets rockets take off from dimensions registered as planets.
 * This also allows the Twilight Forest and the Allthemodium dimensions, for every rocket (addons included).
 */
@Pseudo
@Mixin(targets = "earth.terrarium.adastra.common.planets.AdAstraData", remap = false)
public abstract class AdAstraLaunchMixin {

    @Inject(method = "canLaunchFrom", at = @At("HEAD"), cancellable = true, require = 0)
    private static void utilitiesextras$moreDimensions(ResourceKey<Level> dimension, CallbackInfoReturnable<Boolean> cir) {
        boolean allowed = switch (dimension.location().getNamespace()) {
            case "twilightforest" -> TweaksCommonConfig.isOn(TweaksCommonConfig.AD_ASTRA_FROM_TWILIGHT);
            case "allthemodium" -> TweaksCommonConfig.isOn(TweaksCommonConfig.AD_ASTRA_FROM_ALLTHEMODIUM);
            default -> false;
        };
        if (allowed) {
            cir.setReturnValue(true);
        }
    }
}
