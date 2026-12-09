package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "sonar.fluxnetworks.common.level.FluxChunkLoading", remap = false)
public abstract class FluxChunkLoadingMixin {

    /** Al cargar el mundo Flux elimina los tickets guardados si ve la carga desactivada. */
    @ModifyExpressionValue(method = "forceloadChunks", at = @At(value = "FIELD",
            target = "Lsonar/fluxnetworks/FluxConfig;enableChunkLoading:Z"), remap = false, require = 0)
    private static boolean utilitiesextras$noChunkLoading(boolean original) {
        return original && !TweaksConfig.isOn(TweaksConfig.FLUX_DISABLE_CHUNK_LOADING);
    }
}
