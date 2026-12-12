package nadiendev.utilitiesextras.world.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;

/** Lootr support: entry point. Sources run on freshly generated chunks only, so opened chests are never refilled. */
public final class LootrSupport {

    private LootrSupport() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(LootrSupport::onChunkLoad);
    }

    private static void onChunkLoad(ChunkEvent.Load event) {
        if (!event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk)
                || !LootrSupportConfig.SPEC.isLoaded() || !LootrSupportConfig.ENABLED.get()) {
            return;
        }
        SpectriteDungeonLoot.onNewChunk(level, chunk);
        SpectriteSkullLoot.onNewChunk(level, chunk);
        ModStructureLootr.onNewChunk(level, chunk);
    }
}
