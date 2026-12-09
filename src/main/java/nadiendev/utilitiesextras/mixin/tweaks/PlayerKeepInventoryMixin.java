package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.tweaks.KeepInventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerKeepInventoryMixin {

    @WrapOperation(method = {"dropEquipment", "getBaseExperienceReward"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean utilitiesextras$keepByDimension(GameRules rules, GameRules.Key<GameRules.BooleanValue> key,
                                                    Operation<Boolean> original) {
        Player self = (Player) (Object) this;
        boolean value = original.call(rules, key);
        return key == GameRules.RULE_KEEPINVENTORY ? KeepInventory.applies(self.level(), value) : value;
    }
}
