package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import sonar.fluxnetworks.api.network.WirelessType;
import sonar.fluxnetworks.client.gui.tab.GuiTabWireless;

/** Permite pulsar el botón del inventario principal, que Flux ignora. */
@Pseudo
@Mixin(value = GuiTabWireless.class, remap = false)
public abstract class FluxWirelessTabMixin {

    @ModifyExpressionValue(method = "onButtonClicked", at = @At(value = "FIELD",
            target = "Lsonar/fluxnetworks/api/network/WirelessType;INVENTORY:Lsonar/fluxnetworks/api/network/WirelessType;"),
            remap = false, require = 0)
    private WirelessType utilitiesextras$clickable(WirelessType original) {
        return TweaksConfig.isOn(TweaksConfig.FLUX_CHARGE_INVENTORY) ? null : original;
    }
}
