package nadiendev.utilitiesextras.mixin.content;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Canciones de tocadiscos que el cliente está reproduciendo. */
@Mixin(LevelRenderer.class)
public interface LevelRendererJukeboxAccessor {

    @Accessor("playingJukeboxSongs")
    Map<BlockPos, SoundInstance> utilitiesextras$jukeboxSongs();
}
