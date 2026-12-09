package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "sonar.fluxnetworks.common.data.FluxPlayerData", remap = false)
public abstract class FluxPlayerDataMixin {

    /** Casillas de WirelessType marcadas; el bit 0 (activar inalámbrico) queda apagado: se enciende desde el controlador. */
    @Unique
    private static final int UTILITIESEXTRAS$ALL_SLOTS = 0b1111110;

    @Shadow(remap = false)
    private int wirelessMode;

    /** Solo afecta a jugadores sin datos guardados: al cargar, lo guardado lo sobrescribe. */
    @Inject(method = "<init>", at = @At("TAIL"), remap = false, require = 0)
    private void utilitiesextras$defaultWireless(CallbackInfo ci) {
        if (TweaksConfig.isOn(TweaksConfig.FLUX_DEFAULT_WIRELESS)) {
            wirelessMode = UTILITIESEXTRAS$ALL_SLOTS;
        }
    }
}
