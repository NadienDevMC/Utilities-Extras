package nadiendev.utilitiesextras.mixin.world;

import java.util.function.Predicate;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.world.structure.StructureSnapshot;
import nadiendev.utilitiesextras.world.structure.StructureStateAccess;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {

    /** Rules of the dimension whose structure starts this thread is creating. */
    @Unique
    private static final ThreadLocal<StructureSnapshot> utilitiesextras$CURRENT = new ThreadLocal<>();

    @WrapMethod(method = "createStructures")
    private void utilitiesextras$createStructures(RegistryAccess registryAccess, ChunkGeneratorStructureState state,
            StructureManager structureManager, ChunkAccess chunk, StructureTemplateManager templates, Operation<Void> original) {
        StructureSnapshot previous = utilitiesextras$CURRENT.get();
        utilitiesextras$CURRENT.set(((StructureStateAccess) state).utilitiesextras$snapshot());
        try {
            original.call(registryAccess, state, structureManager, chunk, templates);
        } finally {
            utilitiesextras$CURRENT.set(previous);
        }
    }

    @WrapOperation(method = "tryGenerateStructure", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/Structure;generate(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/biome/BiomeSource;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/ChunkPos;ILnet/minecraft/world/level/LevelHeightAccessor;Ljava/util/function/Predicate;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;"))
    private StructureStart utilitiesextras$generate(Structure structure, RegistryAccess registryAccess,
            ChunkGenerator generator, BiomeSource biomeSource, RandomState randomState, StructureTemplateManager templates,
            long seed, ChunkPos chunkPos, int references, LevelHeightAccessor height, Predicate<Holder<Biome>> biomes,
            Operation<StructureStart> original) {
        StructureSnapshot snapshot = utilitiesextras$CURRENT.get();
        if (snapshot == null) {
            return original.call(structure, registryAccess, generator, biomeSource, randomState, templates, seed,
                    chunkPos, references, height, biomes);
        }
        if (snapshot.isBlocked(structure)) {
            return StructureStart.INVALID_START;
        }
        StructureStart start = original.call(structure, registryAccess, generator, biomeSource, randomState,
                templates, seed, chunkPos, references, height, snapshot.biomes(structure, biomes));
        return snapshot.filter(structure, start, generator, height, randomState);
    }
}
