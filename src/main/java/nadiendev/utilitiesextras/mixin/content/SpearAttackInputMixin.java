package nadiendev.utilitiesextras.mixin.content;

import nadiendev.utilitiesextras.content.ContentConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraft.spearcore.network.SpearStabAttackPacket;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Con una lanza en la mano el clic izquierdo siempre es una estocada, apunte a lo que apunte, y no pica
 * bloques. Spear Core solo la lanzaba apuntando al aire o a una entidad: mirando al suelo no pasaba nada.
 */
@Mixin(Minecraft.class)
public abstract class SpearAttackInputMixin {

    @Shadow
    public LocalPlayer player;

    @Shadow
    public MultiPlayerGameMode gameMode;

    @Shadow
    protected int missTime;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$spearStab(CallbackInfoReturnable<Boolean> cir) {
        if (!utilitiesextras$holdingSpear() || missTime > 0 || player.isHandsBusy()) {
            return;
        }
        SpearItem spear = (SpearItem) player.getMainHandItem().getItem();
        if (!SpearItem.canPlayerPerformStab(player, spear)) {
            cir.setReturnValue(false);
            return;
        }
        InputEvent.InteractionKeyMappingTriggered input = ClientHooks.onClickInput(0,
                ((Minecraft) (Object) this).options.keyAttack, InteractionHand.MAIN_HAND);
        if (!input.isCanceled()) {
            PacketDistributor.sendToServer(new SpearStabAttackPacket());
            SpearItem.jerotesLungeForwardMaybe(player);
            player.resetAttackStrengthTicker();
        }
        if (input.shouldSwingHand()) {
            player.swing(InteractionHand.MAIN_HAND);
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$spearDoesNotMine(boolean leftClick, CallbackInfo ci) {
        if (utilitiesextras$holdingSpear()) {
            if (!leftClick) {
                missTime = 0;
            }
            gameMode.stopDestroyBlock();
            ci.cancel();
        }
    }

    private boolean utilitiesextras$holdingSpear() {
        return ContentConfig.flag(ContentConfig.VANILLA_SPEAR_BEHAVIOR) && player != null && gameMode != null
                && !player.isSpectator() && player.getMainHandItem().getItem() instanceof SpearItem;
    }
}
