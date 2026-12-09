package nadiendev.utilitiesextras.mixin.world;

import java.util.function.Predicate;

import nadiendev.utilitiesextras.world.structure.StructureRules;
import nadiendev.utilitiesextras.world.structure.StructureSnapshot;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes /locate and maps agree with the structure rules. */
@Mixin(StructureCheck.class)
public abstract class StructureCheckMixin {

    @Shadow
    @Final
    private RegistryAccess registryAccess;
    @Shadow
    @Final
    private StructureTemplateManager structureTemplateManager;
    @Shadow
    @Final
    private ResourceKey<Level> dimension;
    @Shadow
    @Final
    private ChunkGenerator chunkGenerator;
    @Shadow
    @Final
    private RandomState randomState;
    @Shadow
    @Final
    private LevelHeightAccessor heightAccessor;
    @Shadow
    @Final
    private BiomeSource biomeSource;
    @Shadow
    @Final
    private long seed;

    @Inject(method = "canCreateStructure", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$canCreate(ChunkPos chunkPos, Structure structure, CallbackInfoReturnable<Boolean> cir) {
        StructureSnapshot snapshot = StructureRules.get(this.dimension);
        if (snapshot == null) {
            return;
        }
        if (snapshot.isBlocked(structure)) {
            cir.setReturnValue(false);
            return;
        }
        Predicate<Holder<Biome>> biomes = snapshot.overrides().get(structure);
        if (biomes != null) {
            cir.setReturnValue(structure.findValidGenerationPoint(new Structure.GenerationContext(
                    this.registryAccess, this.chunkGenerator, this.biomeSource, this.randomState,
                    this.structureTemplateManager, this.seed, chunkPos, this.heightAccessor, biomes)).isPresent());
        }
    }
}
