package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.ExtrasConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Inventarios alcanzables por las tuberías unidas a un indexador. Nunca carga chunks. */
public final class IndexerNetwork {

    /** Bloques que transmiten la red sin ser indexados (tuberías y nodos de transferencia). */
    public static final TagKey<Block> PIPES = TagKey.create(Registries.BLOCK, UtilitiesExtras.id("indexer_pipes"));

    /** Bloques que son indexadores. */
    public static final TagKey<Block> INDEXERS = TagKey.create(Registries.BLOCK, UtilitiesExtras.id("indexers"));

    private IndexerNetwork() {
    }

    public static List<IItemHandler> find(ServerLevel level, BlockPos origin) {
        List<IItemHandler> found = new ArrayList<>();
        Set<IItemHandler> handlers = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);
        int limit = ExtrasConfig.INDEXER_MAX_BLOCKS.get();
        int range = ExtrasConfig.INDEXER_RANGE.get();
        boolean chain = ExtrasConfig.INDEXER_CHAIN.get();

        while (!queue.isEmpty() && visited.size() <= limit) {
            BlockPos from = queue.poll();
            BlockState fromState = level.getBlockState(from);
            boolean fromRelay = fromState.is(PIPES);
            for (Direction direction : Direction.values()) {
                BlockPos pos = from.relative(direction);
                if (visited.contains(pos) || !level.isLoaded(pos) || pos.distManhattan(origin) > range
                        || blocked(fromState, direction)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (state.is(PIPES)) {
                    if (!blocked(state, direction.getOpposite())) {
                        visited.add(pos);
                        queue.add(pos);
                    }
                    continue;
                }
                // La red es la de las tuberías; los inventarios pegados sin ellas, solo con el encadenado.
                if (!fromRelay && !chain || state.is(INDEXERS)) {
                    continue;
                }
                IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, direction.getOpposite());
                if (handler == null) {
                    continue;
                }
                visited.add(pos);
                if (chain) {
                    queue.add(pos);
                }
                if (handlers.add(handler)) {
                    found.add(handler);
                }
                // Un cofre doble expone todo desde cada mitad: la otra no se cuenta.
                if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
                    BlockPos other = pos.relative(ChestBlock.getConnectedDirection(state));
                    if (visited.add(other) && chain) {
                        queue.add(other);
                    }
                }
            }
        }
        return found;
    }

    /** Lado cerrado con la llave inglesa en una tubería. */
    private static boolean blocked(BlockState state, Direction side) {
        if (!state.is(PIPES)) {
            return false;
        }
        Property<?> property = state.getBlock().getStateDefinition().getProperty(side.getName());
        return property != null && "blocked".equals(state.getValue(property).toString().toLowerCase(Locale.ROOT));
    }
}
