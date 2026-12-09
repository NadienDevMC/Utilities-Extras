package nadiendev.utilitiesextras.world.structure;

import java.util.List;

import nadiendev.utilitiesextras.mixin.world.JigsawStructureAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

/**
 * Underground structures with a fixed Overworld height would hang in the air in a dimension with a
 * lower surface. Only those that stick out of the ground are moved; the rest keep their declared Y.
 */
public final class StructureHeights {

    private static final int ROOF = 4;
    private static final int FLOOR = 5;

    private StructureHeights() {
    }

    public static StructureStart bury(Structure structure, StructureStart start, ChunkGenerator generator,
            LevelHeightAccessor height, RandomState randomState) {
        if (!isUnderground(structure)) {
            return start;
        }
        List<StructurePiece> pieces = start.getPieces();
        // Not start.getBoundingBox(): it is cached and must not be computed before moving.
        BoundingBox box = BoundingBox.encapsulatingBoxes(pieces.stream().map(StructurePiece::getBoundingBox)::iterator)
                .orElse(null);
        if (box == null) {
            return start;
        }
        int surface = Math.min(
                surface(generator, height, randomState, box.getCenter().getX(), box.getCenter().getZ()),
                Math.min(
                        Math.min(surface(generator, height, randomState, box.minX(), box.minZ()),
                                surface(generator, height, randomState, box.minX(), box.maxZ())),
                        Math.min(surface(generator, height, randomState, box.maxX(), box.minZ()),
                                surface(generator, height, randomState, box.maxX(), box.maxZ()))));
        if (box.maxY() < surface) {
            return start;
        }
        int offset = surface - ROOF - box.maxY();
        if (box.minY() + offset < height.getMinBuildHeight() + FLOOR) {
            // Too tall to be buried: drop it if it would float entirely, otherwise leave it as declared.
            return box.minY() >= surface ? StructureStart.INVALID_START : start;
        }
        for (StructurePiece piece : pieces) {
            piece.move(0, offset, 0);
            if (piece instanceof PoolElementStructurePiece pooled) {
                pooled.getJunctions().replaceAll(junction -> new JigsawJunction(junction.getSourceX(),
                        junction.getSourceGroundY() + offset, junction.getSourceZ(), junction.getDeltaY(),
                        junction.getDestProjection()));
            }
        }
        return new StructureStart(structure, start.getChunkPos(), start.getReferences(), new PiecesContainer(pieces));
    }

    private static boolean isUnderground(Structure structure) {
        if (structure instanceof JigsawStructure
                && ((JigsawStructureAccessor) (Object) structure).utilitiesextras$heightmap().isPresent()) {
            return false;
        }
        GenerationStep.Decoration step = structure.step();
        return step == GenerationStep.Decoration.UNDERGROUND_STRUCTURES
                || step == GenerationStep.Decoration.UNDERGROUND_DECORATION
                || step == GenerationStep.Decoration.STRONGHOLDS;
    }

    private static int surface(ChunkGenerator generator, LevelHeightAccessor height, RandomState randomState, int x, int z) {
        return generator.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, height, randomState);
    }
}
