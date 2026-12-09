package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import nadiendev.utilitiesextras.tweaks.KeepInventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerKeepInventoryMixin {

    /** Cuenta la dimensión donde murió ({@code that}), no la de reaparición. */
    @WrapOperation(method = "restoreFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean utilitiesextras$restoreByDimension(GameRules rules, GameRules.Key<GameRules.BooleanValue> key,
                                                       Operation<Boolean> original,
                                                       @Local(argsOnly = true) ServerPlayer that) {
        boolean value = original.call(rules, key);
        return key == GameRules.RULE_KEEPINVENTORY ? KeepInventory.applies(that.level(), value) : value;
    }
}
