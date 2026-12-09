package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin {

    @Inject(method = "isVisibleAccordingToBookData", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$neverOpen(CallbackInfoReturnable<Boolean> cir) {
        if (TweaksClientConfig.isOn(TweaksClientConfig.DISABLE_RECIPE_BOOK)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "setVisible", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$blockOpening(boolean visible, CallbackInfo ci) {
        if (visible && TweaksClientConfig.isOn(TweaksClientConfig.DISABLE_RECIPE_BOOK)) {
            ci.cancel();
        }
    }
}
