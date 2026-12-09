package nadiendev.utilitiesextras.mixin.world;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Los dragones revividos con cristales también dejan huevo. */
@Mixin(EndDragonFight.class)
public abstract class EndDragonFightMixin {

    @ModifyExpressionValue(method = "setDragonKilled", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/level/dimension/end/EndDragonFight;previouslyKilled:Z",
            opcode = 180))
    private boolean utilitiesextras$eggEveryTime(boolean previouslyKilled) {
        return previouslyKilled && !WorldServerConfig.enabled(WorldServerConfig.DRAGON_EGG_EVERY_KILL);
    }
}
