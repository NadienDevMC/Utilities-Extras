package nadiendev.utilitiesextras.world.structure;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

/**
 * Immutable result of the structure rules for one dimension; replaced as a whole on config reload,
 * so world generation threads can read it without locks.
 *
 * @param overrides  structures whose valid biomes differ from vanilla in this dimension
 * @param blocked    structures that must not generate in this dimension
 * @param added      structures added to the Twilight Forest, which must stay away from landmarks
 * @param extraRings ring positions for concentric placements vanilla did not compute
 */
public record StructureSnapshot(
        Map<Structure, Predicate<Holder<Biome>>> overrides,
        Set<Structure> blocked,
        Set<Structure> added,
        int landmarkMargin,
        boolean buryUnderground,
        List<Holder<StructureSet>> sets,
        Map<Structure, List<StructurePlacement>> placements,
        Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> extraRings) {

    public boolean isBlocked(Structure structure) {
        return blocked.contains(structure);
    }

    public Predicate<Holder<Biome>> biomes(Structure structure, Predicate<Holder<Biome>> original) {
        return overrides.getOrDefault(structure, original);
    }

    public StructureStart filter(Structure structure, StructureStart start, ChunkGenerator generator,
            LevelHeightAccessor height, RandomState randomState) {
        if (!start.isValid()) {
            return start;
        }
        if (buryUnderground && overrides.containsKey(structure)) {
            start = StructureHeights.bury(structure, start, generator, height, randomState);
        }
        if (start.isValid() && added.contains(structure)
                && TwilightLandmarks.isNearLandmark(start.getBoundingBox(), landmarkMargin)) {
            return StructureStart.INVALID_START;
        }
        return start;
    }
}
