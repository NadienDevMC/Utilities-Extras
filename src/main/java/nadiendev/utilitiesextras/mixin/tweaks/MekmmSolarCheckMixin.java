package nadiendev.utilitiesextras.mixin.tweaks;

import nadiendev.utilitiesextras.tweaks.SolarCheckAccess;
import nadiendev.utilitiesextras.tweaks.TweaksCommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Chequeo de sol de Mekanism More Machine. Solo expone lo necesario: lo comparten otras máquinas solares,
 * así que las listas las aplica únicamente quien lo pide (ver {@link LargeSolarActivatorMixin}).
 */
@Pseudo
@Mixin(targets = "com.jerry.mekmm.common.util.WorldUtil$SolarCheck", remap = false)
public abstract class MekmmSolarCheckMixin implements SolarCheckAccess {

    @Shadow
    protected boolean canSeeSun;

    @Shadow
    @Final
    protected Level world;

    @Shadow
    @Final
    protected BlockPos pos;

    @Unique
    @Override
    public void utilitiesextras$applyDimensionLists() {
        if (TweaksCommonConfig.listed(TweaksCommonConfig.SOLAR_ACTIVATOR_BLACKLIST, world)) {
            canSeeSun = false;
        } else if (TweaksCommonConfig.listed(TweaksCommonConfig.SOLAR_ACTIVATOR_WHITELIST, world)) {
            canSeeSun = !world.dimensionType().hasSkyLight() || world.canSeeSky(pos);
        }
    }
}
