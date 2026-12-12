package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/** Portales de otros mods: cuáles son y qué forma tienen. No depende de ningún mod. */
public final class ModdedPortals {

    /** Bloques que son portales sin implementar la interfaz de vanilla. */
    public static final TagKey<Block> TAG = TagKey.create(Registries.BLOCK, UtilitiesExtras.id("viewable_portals"));
    private static final int MAX_BLOCKS = 128;

    /**
     * Portal plano formado por bloques iguales contiguos.
     *
     * @param axis eje de un portal vertical, o null si es horizontal
     * @param base centro de la superficie (horizontal) o de la base (vertical)
     */
    public record Shape(List<BlockPos> blocks, @Nullable Direction.Axis axis, Vec3 base, AABB box) {
        public BlockPos key() {
            return blocks.getFirst();
        }
    }

    private ModdedPortals() {
    }

    /** Los portales vanilla se tratan aparte; los del End quedan fuera. */
    public static boolean isModdedPortal(BlockState state) {
        Block block = state.getBlock();
        if (block == Blocks.NETHER_PORTAL || block == Blocks.END_PORTAL || block == Blocks.END_GATEWAY
                || !(block instanceof Portal || state.is(TAG) || state.is(BlockTags.PORTALS))) {
            return false;
        }
        // Un portal apagado no lleva a ningún sitio
        for (Property<?> property : state.getProperties()) {
            if (property.getName().equals("active") && Boolean.FALSE.equals(state.getValue(property))) {
                return false;
            }
        }
        return true;
    }

    /** Altura de la cara visible de un portal horizontal dentro de su bloque. */
    public static double surface(BlockGetter level, BlockPos pos, BlockState state) {
        // Twilight Forest pinta el agua del portal a 13/16, sea cual sea su caja
        if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("twilightforest")) {
            return 13.0 / 16.0;
        }
        VoxelShape shape = state.getShape(level, pos);
        return shape.isEmpty() ? 0.75 : Math.min(shape.max(Direction.Axis.Y), 1.0);
    }

    /**
     * @param loaded posiciones que se pueden consultar sin cargar chunks
     * @return vacío si los bloques no forman un plano
     */
    public static Optional<Shape> shape(BlockGetter level, BlockPos start, Predicate<BlockPos> loaded) {
        BlockState state = level.getBlockState(start);
        List<BlockPos> blocks = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());
        seen.add(start.immutable());
        while (!queue.isEmpty() && blocks.size() < MAX_BLOCKS) {
            BlockPos pos = queue.poll();
            blocks.add(pos);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next) && loaded.test(next) && level.getBlockState(next).is(state.getBlock())) {
                    queue.add(next);
                }
            }
        }
        blocks.sort(null);
        AABB box = new AABB(blocks.getFirst());
        for (BlockPos pos : blocks) {
            box = box.minmax(new AABB(pos));
        }
        boolean flatX = box.getXsize() == 1;
        boolean flatY = box.getYsize() == 1;
        boolean flatZ = box.getZsize() == 1;
        Direction.Axis declared = declaredAxis(state);
        Direction.Axis axis;
        if (flatY && !flatX && !flatZ) {
            axis = null;
        } else if (declared == Direction.Axis.X && flatZ || declared == Direction.Axis.Z && flatX) {
            axis = declared;
        } else if (flatY) {
            axis = null;
        } else if (flatZ) {
            axis = Direction.Axis.X;
        } else if (flatX) {
            axis = Direction.Axis.Z;
        } else {
            return Optional.empty();
        }
        Vec3 center = box.getCenter();
        double y = axis == null ? box.minY + surface(level, blocks.getFirst(), state) : box.minY;
        return Optional.of(new Shape(List.copyOf(blocks), axis, new Vec3(center.x, y, center.z), box));
    }

    @Nullable
    private static Direction.Axis declaredAxis(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (state.getValue(property) instanceof Direction.Axis axis) {
                return axis;
            }
        }
        return null;
    }
}
