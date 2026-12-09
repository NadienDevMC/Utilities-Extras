package nadiendev.utilitiesextras.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * AE2 fills crater lakes up to Level#getSeaLevel, which is always 63. In the Twilight Forest (sea
 * level 0) that built walls of water and gravel high above the ground.
 */
@Pseudo
@Mixin(targets = "appeng.worldgen.meteorite.MeteoritePlacer", remap = false)
public abstract class MeteoritePlacerMixin {

    @WrapOperation(method = "placeCraterLake", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/LevelAccessor;getSeaLevel()I"))
    private int utilitiesextras$dimensionSeaLevel(LevelAccessor level, Operation<Integer> original) {
        if (level instanceof ServerLevelAccessor server
                && WorldServerConfig.enabled(WorldServerConfig.METEORITE_LAKE_FIX)) {
            return server.getLevel().getChunkSource().getGenerator().getSeaLevel();
        }
        return original.call(level);
    }
}
