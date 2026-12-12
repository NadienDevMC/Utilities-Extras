package nadiendev.utilitiesextras.world.compat;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.fml.ModList;

/**
 * Turns loot containers into Lootr blocks by registry id, so Lootr is never a compile or load dependency.
 * Works directly on a chunk that is still being loaded.
 */
public final class LootrConverter {

    public static final String LOOTR = "lootr";
    private static final TagKey<Block> LOOTR_CONVERTS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(LOOTR, "convert/blocks"));

    private LootrConverter() {
    }

    public static boolean lootrLoaded() {
        return ModList.get().isLoaded(LOOTR);
    }

    /** True when Lootr converts this block by itself (vanilla chests, barrels, shulkers, tagged modded chests...). */
    public static boolean lootrHandles(BlockState state) {
        return state.is(LOOTR_CONVERTS);
    }

    /** The Lootr block that replaces this one, or empty if it is not a chest-like block or already Lootr. */
    public static Optional<Block> target(BlockState state, boolean extraBlock) {
        Block block = state.getBlock();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (LOOTR.equals(id.getNamespace())) {
            return Optional.empty();
        }
        String name;
        if (block instanceof TrappedChestBlock || (block instanceof ChestBlock && id.getPath().contains("trapped"))) {
            name = "lootr_trapped_chest";
        } else if (block instanceof ChestBlock || extraBlock) {
            name = "lootr_chest";
        } else if (block instanceof BarrelBlock) {
            name = "lootr_barrel";
        } else {
            return Optional.empty();
        }
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(LOOTR, name))
                .filter(target -> target != block);
    }

    /** Sets the loot table on the container at the position (creating it if needed). */
    public static void setLoot(LevelChunk chunk, BlockPos pos, ResourceKey<LootTable> table, long seed) {
        BlockEntity entity = chunk.getBlockEntity(pos);
        if (entity instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(table, seed);
            container.setChanged();
        }
    }

    /**
     * Replaces the block with the Lootr one (same facing, chest side and water) and keeps the loot table.
     * Returns false if nothing was converted.
     */
    public static boolean convert(LevelChunk chunk, BlockPos pos, ResourceKey<LootTable> table, long seed, boolean extraBlock) {
        BlockState old = chunk.getBlockState(pos);
        Optional<Block> target = target(old, extraBlock);
        if (target.isEmpty()) {
            return false;
        }
        BlockState state = target.get().defaultBlockState();
        for (Property<?> property : old.getProperties()) {
            state = copy(old, state, property);
        }
        // Lootr chests do not join into double chests; a leftover LEFT/RIGHT half renders broken
        if (state.hasProperty(ChestBlock.TYPE)) {
            state = state.setValue(ChestBlock.TYPE, ChestType.SINGLE);
        }
        chunk.setBlockState(pos, state, false);
        setLoot(chunk, pos, table, seed);
        return true;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
        if (!to.hasProperty(property)) {
            return to;
        }
        return to.setValue(property, from.getValue(property));
    }
}
