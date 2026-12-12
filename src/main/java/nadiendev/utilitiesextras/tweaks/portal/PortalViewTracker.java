package nadiendev.utilitiesextras.tweaks.portal;

import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Observadores de la vista de portales: quien pidió la foto de un destino recibe después los cambios de bloque
 * de esa caja casi al instante ({@link PortalViewDelta}). Sin observadores no hace nada.
 */
public final class PortalViewTracker {

    /** Una petición de foto renueva la suscripción este tiempo. */
    private static final int EXPIRE_TICKS = 100;
    private static final int FLUSH_INTERVAL = 2;
    /** Con más cambios pendientes que esto se pide la foto entera. */
    private static final int MAX_PENDING = 6000;

    private static final Map<Key, Sub> SUBS = new HashMap<>();
    private static final Map<ResourceKey<Level>, List<Sub>> BY_LEVEL = new HashMap<>();
    private static volatile boolean any;

    private record Key(UUID player, BlockPos portal) {
    }

    private static final class Sub {
        private final Key key;
        private final ResourceKey<Level> origin;
        private final ResourceKey<Level> dimension;
        private final Vec3 anchor;
        private final int minX;
        private final int minY;
        private final int minZ;
        private long expires;
        private final IntOpenHashSet pending = new IntOpenHashSet();
        private boolean overflow;

        private Sub(Key key, ResourceKey<Level> origin, ResourceKey<Level> dimension, Vec3 anchor, long expires) {
            this.key = key;
            this.origin = origin;
            this.dimension = dimension;
            this.anchor = anchor;
            BlockPos min = PortalViewData.minCorner(anchor);
            this.minX = min.getX();
            this.minY = min.getY();
            this.minZ = min.getZ();
            this.expires = expires;
        }

        private boolean near(BlockPos pos, int radius) {
            return pos.getX() + radius >= minX && pos.getX() - radius < minX + PortalViewData.SIZE_X
                    && pos.getY() + radius >= minY && pos.getY() - radius < minY + PortalViewData.SIZE_Y
                    && pos.getZ() + radius >= minZ && pos.getZ() - radius < minZ + PortalViewData.SIZE_Z;
        }

        private void mark(BlockPos pos, int radius) {
            if (overflow) {
                return;
            }
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        int x = pos.getX() + dx - minX;
                        int y = pos.getY() + dy - minY;
                        int z = pos.getZ() + dz - minZ;
                        if (x >= 0 && y >= 0 && z >= 0 && x < PortalViewData.SIZE_X && y < PortalViewData.SIZE_Y
                                && z < PortalViewData.SIZE_Z) {
                            pending.add((y * PortalViewData.SIZE_Z + z) * PortalViewData.SIZE_X + x);
                        }
                    }
                }
            }
            if (pending.size() > MAX_PENDING) {
                pending.clear();
                overflow = true;
            }
        }
    }

    private PortalViewTracker() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(PortalViewTracker::onServerTick);
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> removePlayer(event.getEntity().getUUID()));
        gameBus.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> removePlayer(event.getEntity().getUUID()));
    }

    /** Renueva (o crea) la suscripción del jugador a la caja de destino de ese portal. */
    public static void subscribe(ServerPlayer player, BlockPos portal, ResourceKey<Level> destination, Vec3 anchor,
            long now) {
        Key key = new Key(player.getUUID(), portal.immutable());
        Sub old = SUBS.get(key);
        if (old != null && old.dimension.equals(destination) && old.anchor.equals(anchor)
                && old.origin.equals(player.level().dimension())) {
            old.expires = now + EXPIRE_TICKS;
            return;
        }
        if (old != null) {
            remove(old);
        }
        Sub sub = new Sub(key, player.level().dimension(), destination, anchor, now + EXPIRE_TICKS);
        SUBS.put(key, sub);
        BY_LEVEL.computeIfAbsent(destination, level -> new ArrayList<>()).add(sub);
        any = true;
    }

    /** Llamado desde el mixin de {@code ServerLevel.sendBlockUpdated}: debe ser muy barato. */
    public static void onBlockChanged(ServerLevel level, BlockPos pos, BlockState oldState, BlockState newState) {
        if (!any) {
            return;
        }
        List<Sub> subs = BY_LEVEL.get(level.dimension());
        if (subs == null) {
            return;
        }
        // Qué celdas vecinas pueden cambiar de luz: más si el bloque emite o tapa luz de otra manera
        int radius = 0;
        if (oldState.getLightEmission() != newState.getLightEmission()) {
            radius = 3;
        } else if (oldState.canOcclude() != newState.canOcclude()) {
            radius = 1;
        }
        for (Sub sub : subs) {
            if (sub.near(pos, radius)) {
                sub.mark(pos, radius);
            }
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (!any) {
            return;
        }
        MinecraftServer server = event.getServer();
        long now = server.getTickCount();
        if (now % FLUSH_INTERVAL != 0) {
            return;
        }
        boolean enabled = TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_SERVER) && TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_LIVE);
        Iterator<Sub> iterator = SUBS.values().iterator();
        while (iterator.hasNext()) {
            Sub sub = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(sub.key.player);
            ServerLevel level = server.getLevel(sub.dimension);
            if (!enabled || now > sub.expires || player == null || level == null
                    || !player.level().dimension().equals(sub.origin)) {
                iterator.remove();
                detach(sub);
                continue;
            }
            flush(sub, player, level);
        }
        any = !SUBS.isEmpty();
    }

    private static void flush(Sub sub, ServerPlayer player, ServerLevel level) {
        if (sub.overflow) {
            sub.overflow = false;
            sub.pending.clear();
            PacketDistributor.sendToPlayer(player,
                    new PortalViewDelta(sub.key.portal, true, new int[0], new int[0], new byte[0]));
            return;
        }
        if (sub.pending.isEmpty()) {
            return;
        }
        boolean sky = level.dimensionType().hasSkyLight();
        int darken = sky ? level.getSkyDarken() : 0;
        int ambient = PortalNetwork.ambient(level);
        int[] cells = new int[Math.min(sub.pending.size(), PortalViewDelta.MAX_CELLS)];
        int[] states = new int[cells.length];
        byte[] light = new byte[cells.length];
        int count = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        IntIterator cellIterator = sub.pending.iterator();
        while (cellIterator.hasNext() && count < cells.length) {
            int cell = cellIterator.nextInt();
            cellIterator.remove();
            int x = cell % PortalViewData.SIZE_X;
            int z = cell / PortalViewData.SIZE_X % PortalViewData.SIZE_Z;
            int y = cell / (PortalViewData.SIZE_X * PortalViewData.SIZE_Z);
            pos.set(sub.minX + x, sub.minY + y, sub.minZ + z);
            if (!level.isLoaded(pos)) {
                continue;
            }
            cells[count] = cell;
            states[count] = Block.getId(level.getBlockState(pos));
            light[count] = (byte) PortalNetwork.cellLight(level, pos, sky, darken, ambient);
            count++;
        }
        if (count == 0) {
            return;
        }
        if (count < cells.length) {
            cells = Arrays.copyOf(cells, count);
            states = Arrays.copyOf(states, count);
            light = Arrays.copyOf(light, count);
        }
        PacketDistributor.sendToPlayer(player, new PortalViewDelta(sub.key.portal, false, cells, states, light));
    }

    private static void detach(Sub sub) {
        List<Sub> list = BY_LEVEL.get(sub.dimension);
        if (list != null) {
            list.remove(sub);
            if (list.isEmpty()) {
                BY_LEVEL.remove(sub.dimension);
            }
        }
    }

    private static void remove(Sub sub) {
        SUBS.remove(sub.key);
        detach(sub);
        any = !SUBS.isEmpty();
    }

    private static void removePlayer(UUID player) {
        List<Sub> mine = new ArrayList<>();
        for (Sub sub : SUBS.values()) {
            if (sub.key.player.equals(player)) {
                mine.add(sub);
            }
        }
        mine.forEach(PortalViewTracker::remove);
    }

    /** Vacía todo, al cerrar el servidor. */
    public static void clear() {
        SUBS.clear();
        BY_LEVEL.clear();
        any = false;
    }
}
