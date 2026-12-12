package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.portal.PortalInteractionServer;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/** Descarta los paquetes que dependen del nivel del cliente mientras el jugador interactua a traves de un portal. */
@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class PortalInteractPacketMixin {

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketSendListener;)V",
            at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$dropWhilePortalInteract(Packet<?> packet, @Nullable PacketSendListener listener,
            CallbackInfo callback) {
        if (((Object) this) instanceof ServerGamePacketListenerImpl game
                && PortalInteractionServer.shouldDrop(game, packet)) {
            callback.cancel();
        }
    }
}
