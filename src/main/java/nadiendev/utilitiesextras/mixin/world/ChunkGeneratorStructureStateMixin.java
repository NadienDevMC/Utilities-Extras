package nadiendev.utilitiesextras.mixin.world;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import nadiendev.utilitiesextras.world.structure.StructureRules;
import nadiendev.utilitiesextras.world.structure.StructureSnapshot;
import nadiendev.utilitiesextras.world.structure.StructureStateAccess;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkGeneratorStructureState.class)
public abstract class ChunkGeneratorStructureStateMixin implements StructureStateAccess {

    @Shadow
    @Final
    private BiomeSource biomeSource;

    @Shadow
    @Final
    @Mutable
    private List<Holder<StructureSet>> possibleStructureSets;

    @Shadow
    @Final
    private Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> ringPositions;

    @Shadow
    public abstract void ensureStructuresGenerated();

    @Shadow
    private CompletableFuture<List<ChunkPos>> generateRingPositions(Holder<StructureSet> set, ConcentricRingsStructurePlacement placement) {
        throw new AssertionError();
    }

    @Unique
    private ServerLevel utilitiesextras$level;

    @Unique
    private List<Holder<StructureSet>> utilitiesextras$vanillaSets;

    @Unique
    private volatile StructureSnapshot utilitiesextras$snapshot;

    @Override
    public void utilitiesextras$bind(ServerLevel level) {
        this.utilitiesextras$level = level;
        this.utilitiesextras$vanillaSets = this.possibleStructureSets;
        this.utilitiesextras$rebuild();
    }

    @Override
    public void utilitiesextras$rebuild() {
        if (this.utilitiesextras$level == null) {
            return;
        }
        // Vanilla positions are computed once, from the untouched set list.
        this.ensureStructuresGenerated();
        StructureSnapshot snapshot = StructureRules.build(
                this.utilitiesextras$level,
                this.biomeSource.possibleBiomes(),
                this.utilitiesextras$vanillaSets,
                this.ringPositions.keySet(),
                set -> this.generateRingPositions(set, (ConcentricRingsStructurePlacement) set.value().placement()));
        this.utilitiesextras$snapshot = snapshot;
        this.possibleStructureSets = snapshot.sets();
    }

    @Override
    public StructureSnapshot utilitiesextras$snapshot() {
        return this.utilitiesextras$snapshot;
    }

    @Inject(method = "getPlacementsForStructure", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$placements(Holder<Structure> structure, CallbackInfoReturnable<List<StructurePlacement>> cir) {
        StructureSnapshot snapshot = this.utilitiesextras$snapshot;
        if (snapshot != null) {
            cir.setReturnValue(snapshot.placements().getOrDefault(structure.value(), List.of()));
        }
    }

    @Inject(method = "getRingPositionsFor", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$rings(ConcentricRingsStructurePlacement placement, CallbackInfoReturnable<List<ChunkPos>> cir) {
        StructureSnapshot snapshot = this.utilitiesextras$snapshot;
        if (snapshot != null) {
            CompletableFuture<List<ChunkPos>> extra = snapshot.extraRings().get(placement);
            if (extra != null) {
                cir.setReturnValue(extra.join());
            }
        }
    }
}
