package nadiendev.utilitiesextras.mixin.world;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import nadiendev.utilitiesextras.world.DimensionDepth;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RegistryDataLoader.class)
public abstract class RegistryDataLoaderMixin {

    @ModifyExpressionValue(method = "loadElementFromResource", at = @At(value = "INVOKE",
            target = "Lcom/google/gson/JsonParser;parseReader(Ljava/io/Reader;)Lcom/google/gson/JsonElement;", remap = false))
    private static JsonElement utilitiesextras$deepDimensions(JsonElement json, @Local(argsOnly = true) ResourceKey<?> key) {
        return DimensionDepth.apply(key, json);
    }
}
