package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.registry.WorldBlocks;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import nadiendev.utilitiesextras.world.portal.PortalLinks;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** Calcula a dónde lleva un portal sin crear nada en el destino, y lo precarga. */
public final class PortalDestinations {

    /** Caduca solo: no hay que retirarlo y no se guarda con el mundo. */
    private static final TicketType<ChunkPos> TICKET =
            TicketType.create("utilitiesextras_portal", Comparator.comparingLong(ChunkPos::toLong), 200);
    private static final int PRELOAD_INTERVAL = 40;
    private static final Map<GlobalPos, CompletableFuture<Boolean>> GENERATED = new ConcurrentHashMap<>();

    /**
     * @param anchor punto del destino que corresponde al centro de la base del portal de origen
     * @param axis   eje del portal de destino, o null si la llegada mira siempre a {@code facing}
     * @param facing dirección de llegada cuando no hay eje
     * @param exists false si el portal de salida todavía no existe
     */
    public record Destination(ServerLevel level, Vec3 anchor, @Nullable Direction.Axis axis, Direction facing,
            boolean exists) {
    }

    private PortalDestinations() {
    }

    public static boolean isPortal(BlockState state) {
        return isBuiltIn(state)
                || TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_END) && state.is(Blocks.END_PORTAL)
                || TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_MODDED) && ModdedPortals.isModdedPortal(state);
    }

    /** Los que lleva el propio mod; el resto pasa por {@link ModdedPortals}. */
    public static boolean isBuiltIn(BlockState state) {
        return state.is(Blocks.NETHER_PORTAL) || state.is(WorldBlocks.END_FRAME_PORTAL.get());
    }

    /** Rectángulo del portal al que pertenece {@code pos}. */
    public static BlockUtil.FoundRectangle rectangle(BlockGetter level, BlockPos pos, BlockState state) {
        Direction.Axis axis = state.getValue(BlockStateProperties.HORIZONTAL_AXIS);
        return BlockUtil.getLargestRectangleAround(pos, axis, 21, Direction.Axis.Y, 21,
                other -> level.getBlockState(other) == state);
    }

    /** Centro de la base del rectángulo. */
    public static Vec3 bottomCenter(BlockUtil.FoundRectangle rectangle, Direction.Axis axis) {
        double half = rectangle.axis1Size / 2.0;
        BlockPos min = rectangle.minCorner;
        return axis == Direction.Axis.X
                ? new Vec3(min.getX() + half, min.getY(), min.getZ() + 0.5)
                : new Vec3(min.getX() + 0.5, min.getY(), min.getZ() + half);
    }

    public static void preload(Destination destination, int radius) {
        ChunkPos chunk = new ChunkPos(BlockPos.containing(destination.anchor()));
        destination.level().getChunkSource().addRegionTicket(TICKET, chunk, radius, chunk);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % PRELOAD_INTERVAL != 0
                || player.isSpectator() || !TweaksConfig.isOn(TweaksConfig.PORTAL_PRELOAD)) {
            return;
        }
        BlockPos pos = player.blockPosition();
        BlockState state = player.serverLevel().getBlockState(pos);
        if (isPortal(state)) {
            find(player, pos, state).ifPresent(found -> preload(found, TweaksConfig.PORTAL_PRELOAD_RADIUS.get()));
        }
    }

    public static Optional<Destination> find(ServerPlayer player, BlockPos pos, BlockState state) {
        ServerLevel level = player.serverLevel();
        if (state.is(Blocks.END_PORTAL)) {
            return end(player, level);
        }
        if (!isBuiltIn(state)) {
            return modded(level, pos, state);
        }
        return state.is(Blocks.NETHER_PORTAL) ? nether(player, level, pos, state) : end(player, level);
    }

    /** Nunca se pregunta al portal: solo lo que ya se sabe, sin crear nada. */
    private static Optional<Destination> modded(ServerLevel level, BlockPos pos, BlockState state) {
        Optional<ModdedPortals.Shape> shape = ModdedPortals.shape(level, pos, level::isLoaded);
        if (shape.isEmpty()) {
            return Optional.empty();
        }
        if (TwilightPortals.matches(state)) {
            Optional<Destination> twilight = TwilightPortals.find(level, shape.get());
            if (twilight.isPresent()) {
                return twilight;
            }
        }
        return PortalMemory.get(level.getServer()).find(GlobalPos.of(level.dimension(), pos)).flatMap(link -> {
            ServerLevel target = level.getServer().getLevel(link.dimension());
            return target == null ? Optional.empty()
                    : Optional.of(new Destination(target, link.anchor(), link.axis(), link.facing(), true));
        });
    }

    private static Optional<Destination> nether(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        ResourceKey<Level> key = level.dimension() == Level.NETHER ? Level.OVERWORLD : Level.NETHER;
        boolean linkFix = WorldServerConfig.enabled(WorldServerConfig.NETHER_PORTAL_LINK_FIX);
        if (level.dimension() == Level.NETHER && linkFix
                && WorldServerConfig.enabled(WorldServerConfig.NETHER_PORTALS_EVERYWHERE)) {
            key = PortalLinks.netherOrigin(player, pos).orElse(key);
        }
        ServerLevel target = level.getServer().getLevel(key);
        if (target == null) {
            return Optional.empty();
        }
        WorldBorder border = target.getWorldBorder();
        double scale = DimensionType.getTeleportationScale(level.dimensionType(), target.dimensionType());
        BlockPos scaled = border.clampToBounds(pos.getX() * scale, pos.getY(), pos.getZ() * scale);
        Optional<BlockPos> exit = linkFix
                ? PortalLinks.findNether(player, target, pos).filter(border::isWithinBounds)
                : Optional.empty();
        if (exit.isEmpty()) {
            exit = target.getPortalForcer().findClosestPortalPosition(scaled, key == Level.NETHER, border);
        }
        if (exit.isEmpty()) {
            // Sin portal de salida: solo se precarga la zona donde se creará
            return Optional.of(new Destination(target, Vec3.atBottomCenterOf(scaled), null, Direction.SOUTH, false));
        }
        BlockState exitState = target.getBlockState(exit.get());
        Direction.Axis axis = exitState.getValue(BlockStateProperties.HORIZONTAL_AXIS);
        return Optional.of(new Destination(target,
                bottomCenter(rectangle(target, exit.get(), exitState), axis), axis, Direction.SOUTH, true));
    }

    private static Optional<Destination> end(ServerPlayer player, ServerLevel level) {
        boolean leaving = level.dimension() == Level.END;
        ServerLevel target = level.getServer().getLevel(leaving ? Level.OVERWORLD : Level.END);
        if (target == null) {
            return Optional.empty();
        }
        if (!leaving) {
            // La plataforma no se crea al mirar, y un End sin explorar no se genera
            return Optional.of(new Destination(target, Vec3.atBottomCenterOf(ServerLevel.END_SPAWN_POINT), null,
                    Direction.WEST, isGenerated(target, new ChunkPos(ServerLevel.END_SPAWN_POINT))));
        }
        return endExit(player);
    }

    /** A dónde saca a este jugador un portal del End estando en el End: el portal por el que entró. */
    private static Optional<Destination> endExit(ServerPlayer player) {
        if (WorldServerConfig.enabled(WorldServerConfig.END_PORTAL_LINK_FIX)) {
            Optional<GlobalPos> entry = PortalLinks.endEntry(player);
            ServerLevel origin = entry.map(pos -> player.server.getLevel(pos.dimension())).orElse(null);
            if (origin != null) {
                // Primero se carga la zona; el punto exacto se calcula en la siguiente petición
                if (!isLoaded(origin, entry.get().pos())) {
                    return Optional.of(arrival(origin, Vec3.atBottomCenterOf(entry.get().pos())));
                }
                Optional<DimensionTransition> back = PortalLinks.findEndReturn(player);
                if (back.isPresent()) {
                    return Optional.of(arrival(back.get().newLevel(), back.get().pos()));
                }
            }
            // Sin portal recordado no se muestra nada: buscar la fortaleza solo por mirar la generaría
            return Optional.empty();
        }
        BlockPos respawn = player.getRespawnPosition();
        ServerLevel home = player.server.getLevel(player.getRespawnDimension());
        if (respawn != null && home != null && !isLoaded(home, respawn)) {
            return Optional.of(arrival(home, Vec3.atBottomCenterOf(respawn)));
        }
        // Con true no se gasta la carga del nexo de reaparición
        DimensionTransition transition =
                player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
        return Optional.of(arrival(transition.newLevel(), transition.pos()));
    }

    private static Destination arrival(ServerLevel level, Vec3 pos) {
        return new Destination(level, pos, null, Direction.SOUTH, true);
    }

    private static boolean isLoaded(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    /** Mira en disco sin bloquear: la primera vez responde que no y el cliente vuelve a preguntar. */
    private static boolean isGenerated(ServerLevel level, ChunkPos chunk) {
        if (level.getChunkSource().getChunkNow(chunk.x, chunk.z) != null) {
            return true;
        }
        GlobalPos key = GlobalPos.of(level.dimension(), chunk.getWorldPosition());
        CompletableFuture<Boolean> saved = GENERATED.computeIfAbsent(key, ignored -> level.getChunkSource().chunkMap
                .read(chunk)
                .thenApply(tag -> tag.map(data -> data.getString("Status").equals("minecraft:full")).orElse(false)));
        if (!saved.isDone()) {
            return false;
        }
        // No se guarda la respuesta: sería de este mundo y el siguiente podría no tener ese chunk
        GENERATED.remove(key);
        return !saved.isCompletedExceptionally() && saved.join();
    }
}
