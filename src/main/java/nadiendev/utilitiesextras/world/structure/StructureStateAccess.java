package nadiendev.utilitiesextras.world.structure;

import net.minecraft.server.level.ServerLevel;

/** Added to ChunkGeneratorStructureState by mixin. */
public interface StructureStateAccess {

    void utilitiesextras$bind(ServerLevel level);

    void utilitiesextras$rebuild();

    StructureSnapshot utilitiesextras$snapshot();
}
