package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Oculta los botones de chunk loading en las pantallas de Flux. */
@Pseudo
@Mixin(targets = {
        "sonar.fluxnetworks.client.gui.GuiFluxDeviceHome",
        "sonar.fluxnetworks.client.gui.popup.PopupConnectionEdit"
}, remap = false)
public abstract class FluxGuiMixin {

    @ModifyExpressionValue(method = "init", at = @At(value = "FIELD",
            target = "Lsonar/fluxnetworks/FluxConfig;enableChunkLoading:Z"), remap = false, require = 0)
    private boolean utilitiesextras$noChunkLoading(boolean original) {
        return original && !TweaksConfig.isOn(TweaksConfig.FLUX_DISABLE_CHUNK_LOADING);
    }
}
