package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.TwilightExtraBiomes;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Pseudo
@Mixin(targets = "twilightforest.world.components.biomesources.TFBiomeProvider")
public abstract class TwilightBiomeSourceMixin {

    @Unique
    private volatile List<Holder<Biome>> utilitiesextras$extras = List.of();

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true, require = 0)
    private void utilitiesextras$addBiomes(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        List<Holder<Biome>> twilight = cir.getReturnValue().distinct().toList();
        utilitiesextras$extras = TwilightExtraBiomes.collect(twilight);
        cir.setReturnValue(Stream.concat(twilight.stream(), utilitiesextras$extras.stream()));
    }

    @Inject(method = "getNoiseBiome", at = @At("RETURN"), cancellable = true, require = 0)
    private void utilitiesextras$replace(int x, int y, int z, Climate.Sampler sampler,
                                         CallbackInfoReturnable<Holder<Biome>> cir) {
        List<Holder<Biome>> extras = utilitiesextras$extras;
        if (!extras.isEmpty()) {
            cir.setReturnValue(TwilightExtraBiomes.pick(cir.getReturnValue(), extras, x, z));
        }
    }
}
