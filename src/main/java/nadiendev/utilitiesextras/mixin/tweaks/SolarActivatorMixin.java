package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.tweaks.TweaksCommonConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mekanism's Solar Neutron Activator needs daylight, which dimensions with a fixed time (Twilight Forest) never have.
 * In whitelisted dimensions it works at full sun; in blacklisted ones it never works.
 */
@Pseudo
@Mixin(targets = "mekanism.common.tile.machine.TileEntitySolarNeutronActivator", remap = false)
public abstract class SolarActivatorMixin {

    @Inject(method = "canSeeSun", at = @At("HEAD"), cancellable = true, require = 0)
    private void utilitiesextras$dimensionLists(CallbackInfoReturnable<Boolean> cir) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null) {
            return;
        }
        if (TweaksCommonConfig.listed(TweaksCommonConfig.SOLAR_ACTIVATOR_BLACKLIST, level)) {
            cir.setReturnValue(false);
        } else if (TweaksCommonConfig.listed(TweaksCommonConfig.SOLAR_ACTIVATOR_WHITELIST, level)) {
            // Sin cielo (Nether, End) no hay nada que exigir.
            cir.setReturnValue(!level.dimensionType().hasSkyLight() || level.canSeeSky(self.getBlockPos().above()));
        }
    }

    @WrapOperation(method = "recalculateProductionRate",
            at = @At(value = "INVOKE", target = "Lmekanism/common/util/WorldUtils;getSunBrightness(Lnet/minecraft/world/level/Level;F)F"),
            require = 0)
    private float utilitiesextras$fullSun(Level level, float partialTicks, Operation<Float> original) {
        return TweaksCommonConfig.listed(TweaksCommonConfig.SOLAR_ACTIVATOR_WHITELIST, level)
                ? 1.0F : original.call(level, partialTicks);
    }
}
