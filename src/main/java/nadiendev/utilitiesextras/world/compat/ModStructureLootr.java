package nadiendev.utilitiesextras.world.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Lootr converts vanilla containers (and the ones in its tags) by itself. This covers the rest: chests and barrels of other mods
 * with a loot table, inside the structures of supported mods (the compat structures of Utilities Extras and the configured mods).
 */
public final class ModStructureLootr {

    /** Mods whose structures are covered by default: the compat groups of Utilities Extras plus Re:Spectrite. */
    private static final Set<String> DEFAULT_MODS = Set.of("ad_astra", "ae2", "aether", "alexscaves", "alexsmobs", "ars_nouveau",
            "artifacts", "biomesoplenty", "biomeswevegone", "botania", "create", "epicfight", "iceandfire", "immersiveengineering",
            "irons_spellbooks", "mowziesmobs", "naturalist", "quark", "tconstruct", "twilightforest", "spectrite");

    private ModStructureLootr() {
    }

    public static void onNewChunk(ServerLevel level, LevelChunk chunk) {
        if (!LootrSupportConfig.enabled(LootrSupportConfig.OTHER_MODS) || !LootrConverter.lootrLoaded()
                || chunk.getBlockEntities().isEmpty() || chunk.getAllReferences().isEmpty()) {
            return;
        }
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        List<StructureStart> starts = new ArrayList<>();
        for (Map.Entry<Structure, LongSet> reference : chunk.getAllReferences().entrySet()) {
            ResourceLocation id = registry.getKey(reference.getKey());
            if (id == null || !covered(id)) {
                continue;
            }
            for (long packed : reference.getValue()) {
                ChunkPos startPos = new ChunkPos(packed);
                ChunkAccess holder = startPos.equals(chunk.getPos()) ? chunk
                        : level.getChunk(startPos.x, startPos.z, ChunkStatus.STRUCTURE_STARTS, false);
                StructureStart start = holder == null ? null : holder.getStartForStructure(reference.getKey());
                if (start != null && start.isValid()) {
                    starts.add(start);
                }
            }
        }
        if (starts.isEmpty()) {
            return;
        }
        for (BlockEntity entity : new ArrayList<>(chunk.getBlockEntities().values())) {
            if (entity instanceof RandomizableContainerBlockEntity && insideAny(starts, entity.getBlockPos())) {
                convert(level, chunk, entity);
            }
        }
    }

    private static void convert(ServerLevel level, LevelChunk chunk, BlockEntity entity) {
        BlockPos pos = entity.getBlockPos();
        BlockState state = chunk.getBlockState(pos);
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (LootrConverter.lootrHandles(state) || excluded(blockId)) {
            return;
        }
        CompoundTag tag = entity.saveWithoutMetadata(level.registryAccess());
        if (!tag.contains("LootTable", Tag.TAG_STRING)) {
            return;
        }
        ResourceLocation tableId = ResourceLocation.tryParse(tag.getString("LootTable"));
        if (tableId == null) {
            return;
        }
        ResourceKey<LootTable> table = ResourceKey.create(Registries.LOOT_TABLE, tableId);
        boolean extra = LootrSupportConfig.EXTRA_BLOCKS.get().contains(blockId.toString());
        LootrConverter.convert(chunk, pos, table, tag.getLong("LootTableSeed"), extra);
    }

    private static boolean insideAny(List<StructureStart> starts, BlockPos pos) {
        for (StructureStart start : starts) {
            if (!start.getBoundingBox().isInside(pos)) {
                continue;
            }
            for (StructurePiece piece : start.getPieces()) {
                if (piece.getBoundingBox().isInside(pos)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Mod id of a structure: the first folder for the compat structures of Utilities Extras, otherwise its namespace. */
    private static String modOf(ResourceLocation id) {
        if ("utilitiesextras".equals(id.getNamespace())) {
            int slash = id.getPath().indexOf('/');
            return slash < 0 ? id.getPath() : id.getPath().substring(0, slash);
        }
        return id.getNamespace();
    }

    private static boolean covered(ResourceLocation id) {
        String mod = modOf(id);
        if (excluded(id) || "minecraft".equals(mod)) {
            return false;
        }
        return DEFAULT_MODS.contains(mod) || LootrSupportConfig.EXTRA_MODS.get().contains(mod);
    }

    private static boolean excluded(ResourceLocation id) {
        List<? extends String> exceptions = LootrSupportConfig.EXCEPTIONS.get();
        return exceptions.contains(id.toString()) || exceptions.contains(id.getNamespace()) || exceptions.contains(modOf(id));
    }
}
