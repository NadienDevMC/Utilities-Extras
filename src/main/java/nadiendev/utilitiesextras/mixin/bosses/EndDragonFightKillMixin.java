package nadiendev.utilitiesextras.mixin.bosses;

import nadiendev.utilitiesextras.bosses.DragonProgression;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cuenta los dragones derrotados: su muerte no pasa por el evento de muerte. */
@Mixin(EndDragonFight.class)
public abstract class EndDragonFightKillMixin {

    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = "setDragonKilled", at = @At("HEAD"))
    private void utilitiesextras$countDragon(EnderDragon dragon, CallbackInfo ci) {
        DragonProgression.onKilled(level, dragon);
    }
}
