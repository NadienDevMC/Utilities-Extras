package nadiendev.utilitiesextras.mixin.content;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.client.MonoAudioStream;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

@Mixin(SoundBufferLibrary.class)
public class SoundBufferLibraryMixin {

    @Inject(method = "getStream", at = @At("RETURN"), cancellable = true)
    private void utilitiesextras$monoDiscs(ResourceLocation location, boolean looping,
                                           CallbackInfoReturnable<CompletableFuture<AudioStream>> callback) {
        if (location.getNamespace().equals(UtilitiesExtras.MOD_ID) && location.getPath().startsWith("sounds/records/")
                && ContentConfig.MONO_MUSIC_DISCS.get()) {
            callback.setReturnValue(callback.getReturnValue().thenApply(MonoAudioStream::new));
        }
    }
}
