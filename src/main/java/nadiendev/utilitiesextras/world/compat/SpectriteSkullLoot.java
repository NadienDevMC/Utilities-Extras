package nadiendev.utilitiesextras.world.compat;

import java.lang.reflect.Field;
import java.util.Map;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

/**
 * The Spectrite Skull places its double chest and then looks for the container while the chunk is still being generated, where it
 * does not exist yet, so the loot table is never set and the chest is empty. Once the chunk is a real chunk this gives those chests
 * the table the skull meant to give them (high tier for the high tier skull, mid tier otherwise) and, with Lootr installed, turns
 * them into Lootr chests. Spectrite classes are only touched by reflection.
 */
public final class SpectriteSkullLoot {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation SKULL = ResourceLocation.fromNamespaceAndPath("spectrite", "spectrite_skull");
    private static final ResourceKey<LootTable> HIGH = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("spectrite", "chests/spectrite_dungeon_high"));
    private static final ResourceKey<LootTable> MID = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("spectrite", "chests/spectrite_dungeon_mid"));
    private static boolean failed;
    private static Field highTierField;

    private SpectriteSkullLoot() {
    }

    public static void onNewChunk(ServerLevel level, LevelChunk chunk) {
        if (failed || !LootrSupportConfig.enabled(LootrSupportConfig.SPECTRITE_DUNGEON) || !ModList.get().isLoaded("spectrite")
                || chunk.getAllReferences().isEmpty()) {
            return;
        }
        try {
            Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            for (Map.Entry<Structure, LongSet> reference : chunk.getAllReferences().entrySet()) {
                if (!SKULL.equals(registry.getKey(reference.getKey()))) {
                    continue;
                }
                for (long packed : reference.getValue()) {
                    ChunkPos startPos = new ChunkPos(packed);
                    ChunkAccess holder = startPos.equals(chunk.getPos()) ? chunk
                            : level.getChunk(startPos.x, startPos.z, ChunkStatus.STRUCTURE_STARTS, false);
                    StructureStart start = holder == null ? null : holder.getStartForStructure(reference.getKey());
                    if (start != null && start.isValid()) {
                        for (StructurePiece piece : start.getPieces()) {
                            fill(chunk, piece);
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            failed = true;
            LOGGER.warn("Re:Spectrite skull loot support disabled: {}", exception.toString());
        }
    }

    private static void fill(LevelChunk chunk, StructurePiece piece) throws ReflectiveOperationException {
        if (!piece.getClass().getName().equals("com.samuel.spectrite.world.SpectriteSkullPiece")) {
            return;
        }
        if (highTierField == null) {
            highTierField = piece.getClass().getDeclaredField("highTierChest");
            highTierField.setAccessible(true);
        }
        ResourceKey<LootTable> table = highTierField.getBoolean(piece) ? HIGH : MID;
        BoundingBox box = piece.getBoundingBox();
        ChunkPos chunkPos = chunk.getPos();
        int minX = Math.max(box.minX(), chunkPos.getMinBlockX());
        int maxX = Math.min(box.maxX(), chunkPos.getMaxBlockX());
        int minZ = Math.max(box.minZ(), chunkPos.getMinBlockZ());
        int maxZ = Math.min(box.maxZ(), chunkPos.getMaxBlockZ());
        boolean lootr = LootrSupportConfig.enabled(LootrSupportConfig.ENABLED) && LootrConverter.lootrLoaded();
        boolean spectriteChests = LootrSupportConfig.SPECTRITE_CHESTS.get();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    pos.set(x, y, z);
                    if (!(chunk.getBlockState(pos).getBlock() instanceof ChestBlock)) {
                        continue;
                    }
                    BlockPos fixed = pos.immutable();
                    BlockEntity entity = chunk.getBlockEntity(fixed);
                    if (!(entity instanceof RandomizableContainerBlockEntity container) || container.getLootTable() != null
                            || !container.isEmpty()) {
                        continue;
                    }
                    long seed = fixed.asLong() ^ 0x5DEECE66DL;
                    boolean vanilla = chunk.getBlockState(fixed).getBlock() == Blocks.CHEST;
                    if (lootr && (vanilla || spectriteChests) && LootrConverter.convert(chunk, fixed, table, seed, false)) {
                        continue;
                    }
                    LootrConverter.setLoot(chunk, fixed, table, seed);
                }
            }
        }
    }
}
