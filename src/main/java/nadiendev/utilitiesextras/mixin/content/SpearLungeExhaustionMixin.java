package nadiendev.utilitiesextras.mixin.content;

import nadiendev.utilitiesextras.content.item.InfinitySpearItem;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** La lanza infinity no gasta comida al embestir con el Lunge de Spear Core. */
@Mixin(SpearItem.class)
public class SpearLungeExhaustionMixin {

    @Redirect(method = "jerotesLungeForwardMaybe", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V"))
    private static void utilitiesextras$freeInfinityLunge(Player player, float amount) {
        if (!(player.getMainHandItem().getItem() instanceof InfinitySpearItem)) {
            player.causeFoodExhaustion(amount);
        }
    }
}
