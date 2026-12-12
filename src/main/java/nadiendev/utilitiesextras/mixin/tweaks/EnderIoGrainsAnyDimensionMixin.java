package nadiendev.utilitiesextras.mixin.tweaks;

import java.util.List;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ender IO fire crafting (burning on bedrock or deepslate) only makes Grains of Infinity in the Overworld.
 * The recipes that give them now work in every dimension, Twilight Forest included.
 */
@Pseudo
@Mixin(targets = "com.enderio.enderio.content.fire_crafting.FireCraftingRecipe", remap = false)
public abstract class EnderIoGrainsAnyDimensionMixin {

    @Shadow
    public abstract List<?> results();

    @Inject(method = "isDimensionValid", at = @At("HEAD"), cancellable = true, require = 0)
    private void utilitiesextras$anyDimension(ResourceKey<Level> dimension, CallbackInfoReturnable<Boolean> cir) {
        if (TweaksConfig.isOn(TweaksConfig.ENDERIO_GRAINS_ANY_DIMENSION) && results().toString().contains("enderio:grains_of_infinity")) {
            cir.setReturnValue(true);
        }
    }
}
