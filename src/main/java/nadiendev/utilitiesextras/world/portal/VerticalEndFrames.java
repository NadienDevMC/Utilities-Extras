package nadiendev.utilitiesextras.world.portal;

import nadiendev.utilitiesextras.registry.WorldBlocks;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/** Portal del End vertical hecho con bloques de marco del End puestos en pared. */
public final class VerticalEndFrames {

    public static final BooleanProperty VERTICAL = BooleanProperty.create("ue_vertical");

    private static final int MIN_SIZE = 2;
    private static final int MAX_SIZE = 21;

    private VerticalEndFrames() {
    }

    /** Un marco pasa a vertical si se apila con otro o sigue una fila que ya lo es. */
    public static boolean shouldStand(BlockState state, LevelReader level, BlockPos pos) {
        if (level.getBlockState(pos.above()).is(Blocks.END_PORTAL_FRAME)
                || level.getBlockState(pos.below()).is(Blocks.END_PORTAL_FRAME)) {
            return true;
        }
        Direction side = state.getValue(EndPortalFrameBlock.FACING).getClockWise();
        return standing(level.getBlockState(pos.relative(side)))
                || standing(level.getBlockState(pos.relative(side.getOpposite())));
    }

    private static boolean standing(BlockState state) {
        return state.is(Blocks.END_PORTAL_FRAME) && state.getValue(VERTICAL);
    }

    private static boolean filled(BlockState state) {
        return standing(state) && state.getValue(EndPortalFrameBlock.HAS_EYE);
    }

    /** Tras poner un ojo: si alguna abertura junto a este marco quedó cerrada, enciende el portal. */
    public static void tryOpen(Level level, BlockPos frame) {
        BlockState state = level.getBlockState(frame);
        if (!filled(state) || !WorldServerConfig.enabled(WorldServerConfig.END_FRAME_PORTALS)
                || level.dimension() != Level.OVERWORLD
                && !WorldServerConfig.enabled(WorldServerConfig.END_PORTALS_EVERYWHERE)) {
            return;
        }
        Direction side = state.getValue(EndPortalFrameBlock.FACING).getClockWise();
        Direction[] plane = {Direction.UP, Direction.DOWN, side, side.getOpposite()};
        for (Direction direction : plane) {
            Set<BlockPos> inside = opening(level, frame.relative(direction), plane, side.getAxis());
            if (inside != null) {
                BlockState portal = WorldBlocks.END_FRAME_PORTAL.get().defaultBlockState()
                        .setValue(EndFramePortalBlock.AXIS, side.getAxis());
                inside.forEach(pos -> level.setBlock(pos, portal, 18));
                level.playSound(null, frame, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.5F, 1.0F);
                return;
            }
        }
    }

    /** Los huecos de un rectángulo rodeado de marcos con ojo, o null si no lo es. */
    private static Set<BlockPos> opening(Level level, BlockPos start, Direction[] plane, Direction.Axis axis) {
        if (!level.getBlockState(start).isAir()) {
            return null;
        }
        Set<BlockPos> inside = new HashSet<>();
        Deque<BlockPos> pending = new ArrayDeque<>();
        inside.add(start);
        pending.add(start);
        while (!pending.isEmpty()) {
            BlockPos pos = pending.pop();
            for (Direction direction : plane) {
                BlockPos next = pos.relative(direction);
                BlockState state = level.getBlockState(next);
                if (filled(state)) {
                    continue;
                }
                if (!state.isAir()) {
                    return null;
                }
                if (inside.add(next)) {
                    if (inside.size() > MAX_SIZE * MAX_SIZE) {
                        return null;
                    }
                    pending.add(next);
                }
            }
        }
        int width = (int) inside.stream().mapToInt(pos -> pos.get(axis)).distinct().count();
        int height = (int) inside.stream().mapToInt(BlockPos::getY).distinct().count();
        boolean rectangle = width * height == inside.size();
        return rectangle && width >= MIN_SIZE && height >= MIN_SIZE
                && width <= MAX_SIZE && height <= MAX_SIZE ? inside : null;
    }
}
