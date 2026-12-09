package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skips the "Preparing for world creation..." message; the previous screen stays while data loads. */
@Mixin(CreateWorldScreen.class)
public class CreateWorldScreenMixin {

    @Inject(method = "queueLoadScreen", at = @At("HEAD"), cancellable = true)
    private static void utilitiesextras$hidePreparingScreen(Minecraft minecraft, Component title, CallbackInfo ci) {
        if (TweaksClientConfig.isOn(TweaksClientConfig.HIDE_PREPARING_WORLD_SCREEN)) {
            ci.cancel();
        }
    }
}
