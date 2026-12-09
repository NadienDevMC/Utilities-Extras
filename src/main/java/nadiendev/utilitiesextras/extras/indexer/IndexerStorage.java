package nadiendev.utilitiesextras.extras.indexer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Estado de todos los indexadores de una dimensión. Se guarda aquí y no en una entidad de bloque
 * para poder dar función también al bloque de Excessive Utilities, que no tiene.
 */
public final class IndexerStorage extends SavedData {

    private static final String NAME = "utilitiesextras_indexers";
    private static final Factory<IndexerStorage> FACTORY = new Factory<>(IndexerStorage::new, IndexerStorage::load);

    private final Map<BlockPos, IndexerState> states = new HashMap<>();

    public static IndexerStorage get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    /** El estado si ya existe. */
    public @Nullable IndexerState peek(BlockPos pos) {
        return states.get(pos);
    }

    public IndexerState state(BlockPos pos) {
        return states.computeIfAbsent(pos.immutable(), key -> new IndexerState(this::setDirty));
    }

    /** Trabaja los pedidos y, si el bloque ya no está, suelta lo que guardaba. */
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        IndexerStorage storage = get(level);
        if (storage.states.isEmpty()) {
            return;
        }
        for (BlockPos pos : List.copyOf(storage.states.keySet())) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            IndexerState state = storage.states.get(pos);
            if (level.getBlockState(pos).is(IndexerNetwork.INDEXERS)) {
                if (level.shouldTickBlocksAt(pos)) {
                    state.tick(level, pos);
                }
            } else {
                storage.states.remove(pos);
                state.dropContents(level, pos);
                storage.setDirty();
            }
        }
    }

    private static IndexerStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        IndexerStorage storage = new IndexerStorage();
        for (Tag element : tag.getList("indexers", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            storage.state(BlockPos.of(entry.getLong("pos"))).load(entry, registries);
        }
        return storage;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        List<CompoundTag> saved = new ArrayList<>();
        states.forEach((pos, state) -> {
            if (!state.isEmpty()) {
                CompoundTag entry = state.save(registries);
                entry.putLong("pos", pos.asLong());
                saved.add(entry);
            }
        });
        ListTag list = new ListTag();
        list.addAll(saved);
        tag.put("indexers", list);
        return tag;
    }
}
