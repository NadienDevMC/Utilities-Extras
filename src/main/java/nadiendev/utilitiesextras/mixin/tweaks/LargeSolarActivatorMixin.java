package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.tweaks.SolarCheckAccess;
import nadiendev.utilitiesextras.tweaks.TweaksCommonConfig;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Activador solar de neutrones grande (Mekanism More Machine): mira el sol en 9 columnas con su propio chequeo.
 * Usa las mismas listas que el activador normal.
 */
@Pseudo
@Mixin(targets = "com.jerry.meklm.common.tile.machine.TileEntityLargeSolarNeutronActivator", remap = false)
public abstract class LargeSolarActivatorMixin {

    @WrapOperation(method = "updateSeeSunCount",
            at = @At(value = "INVOKE",
                    target = "Lcom/jerry/mekmm/common/util/WorldUtil$CachedSolarCheck;recheckCanSeeSun()V"),
            require = 0)
    private void utilitiesextras$dimensionLists(@Coerce Object check, Operation<Void> original) {
        original.call(check);
        if (check instanceof SolarCheckAccess access) {
            access.utilitiesextras$applyDimensionLists();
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
