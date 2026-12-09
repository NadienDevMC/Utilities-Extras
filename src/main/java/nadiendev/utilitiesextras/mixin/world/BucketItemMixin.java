package nadiendev.utilitiesextras.mixin.world;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** El agua de cubos (también con peces y desde dispensadores) no se evapora. */
@Mixin(BucketItem.class)
public abstract class BucketItemMixin {

    @Shadow
    @Final
    public Fluid content;

    @ModifyExpressionValue(method = "emptyContents(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;ultraWarm()Z"))
    private boolean utilitiesextras$keepWater(boolean ultraWarm) {
        return ultraWarm && !(content.is(FluidTags.WATER)
                && WorldServerConfig.enabled(WorldServerConfig.WATER_IN_ALL_DIMENSIONS));
    }
}
