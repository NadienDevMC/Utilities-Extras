package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import sonar.fluxnetworks.api.network.WirelessType;
import sonar.fluxnetworks.common.device.FluxControllerHandler;

import java.util.List;

/**
 * Flux no tiene ningún código que cargue el inventario principal. Se reutiliza el tramo de la barra
 * rápida y se ajustan los espacios según las casillas marcadas.
 */
@Pseudo
@Mixin(value = FluxControllerHandler.class, remap = false)
public abstract class FluxControllerHandlerMixin {

    @Unique
    private boolean utilitiesextras$hotbar;
    @Unique
    private boolean utilitiesextras$main;

    @WrapOperation(method = "updatePlayers", at = @At(value = "INVOKE",
            target = "Lsonar/fluxnetworks/api/network/WirelessType;isActivated(I)Z"), remap = false)
    private boolean utilitiesextras$readSlots(WirelessType type, int mode, Operation<Boolean> original) {
        if (type != WirelessType.HOT_BAR) {
            return original.call(type, mode);
        }
        utilitiesextras$hotbar = original.call(type, mode);
        utilitiesextras$main = original.call(WirelessType.INVENTORY, mode);
        return utilitiesextras$hotbar || utilitiesextras$main;
    }

    @WrapOperation(method = "updatePlayers", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/NonNullList;subList(II)Ljava/util/List;"), remap = false)
    private List<?> utilitiesextras$slotRange(NonNullList<?> items, int from, int to,
                                              Operation<List<?>> original) {
        return original.call(items,
                utilitiesextras$hotbar ? from : to,
                utilitiesextras$main ? Inventory.INVENTORY_SIZE : to);
    }
}
