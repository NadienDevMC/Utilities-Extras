package nadiendev.utilitiesextras.mixin.world;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Al llegar, el ojo apunta a Y 0. En el Overworld eso es bajo tierra y se hunde; en el Bosque
 * Crepuscular Y 0 es el suelo, así que se le manda al fondo del mundo para que también baje.
 */
@Mixin(EyeOfEnder.class)
public abstract class EyeOfEnderMixin {

    @ModifyVariable(method = "signalTo", at = @At("HEAD"), argsOnly = true)
    private BlockPos utilitiesextras$diveInTwilight(BlockPos target) {
        Level level = ((EyeOfEnder) (Object) this).level();
        ResourceLocation dimension = level.dimension().location();
        return dimension.getNamespace().equals("twilightforest") ? target.atY(level.getMinBuildHeight()) : target;
    }
}
