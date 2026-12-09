package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * No abre la pantalla de carga (vanilla o de otro mod) al cambiar de dimensión. La protección de vanilla
 * se mantiene: LocalPlayer no se mueve ni cae mientras su chunk no haya llegado.
 */
@Mixin(ClientPacketListener.class)
public abstract class SeamlessTransitionMixin {

    @WrapOperation(
            method = "startWaitingForNewLevel(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/gui/screens/ReceivingLevelScreen$Reason;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/resources/ResourceKey;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private void utilitiesextras$noLoadingScreen(Minecraft minecraft, Screen screen, Operation<Void> original,
            @Local(argsOnly = true, ordinal = 0) ResourceKey<Level> to,
            @Local(argsOnly = true, ordinal = 1) ResourceKey<Level> from) {
        // En el inicio de sesión y al reaparecer tras morir ambas llegan nulas
        if (to != null && from != null && to != from
                && TweaksClientConfig.isOn(TweaksClientConfig.SEAMLESS_DIMENSION_CHANGE)) {
            if (minecraft.screen instanceof ReceivingLevelScreen || minecraft.screen instanceof AbstractContainerScreen<?>) {
                original.call(minecraft, null);
            }
            return;
        }
        original.call(minecraft, screen);
    }
}
