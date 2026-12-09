package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.world.entity.npc.WanderingTraderSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WanderingTraderSpawner.class)
public abstract class WanderingTraderSpawnerMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$noTrader(CallbackInfoReturnable<Integer> cir) {
        if (TweaksConfig.isOn(TweaksConfig.DISABLE_WANDERING_TRADER)) {
            cir.setReturnValue(0);
        }
    }
}
