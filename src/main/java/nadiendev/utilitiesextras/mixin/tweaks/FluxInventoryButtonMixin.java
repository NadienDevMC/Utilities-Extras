package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sonar.fluxnetworks.api.network.WirelessType;
import sonar.fluxnetworks.client.gui.button.InventoryButton;

/** Quita el "(Disabled)" del nombre del inventario principal. */
@Pseudo
@Mixin(value = InventoryButton.class, remap = false)
public abstract class FluxInventoryButtonMixin {

    @Shadow(remap = false)
    public WirelessType mType;

    @Shadow(remap = false)
    @Final
    @Mutable
    private String mText;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false, require = 0)
    private void utilitiesextras$renameMain(CallbackInfo ci) {
        if (mType == WirelessType.INVENTORY && TweaksConfig.isOn(TweaksConfig.FLUX_CHARGE_INVENTORY)) {
            mText = Component.translatable("utilitiesextras.flux.main_inventory").getString();
        }
    }
}
