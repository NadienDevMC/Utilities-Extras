package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import nadiendev.utilitiesextras.tweaks.client.PortalViewClient;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class PortalNetwork {

    private static final double MAX_DISTANCE = 64.0;
    private static final int MIN_TICKS_BETWEEN_REQUESTS = 8;
    /** Una foto reciente se comparte entre peticiones y jugadores: así refrescar es barato. */
    private static final int CACHE_TICKS = 40;
    private static final int CACHE_SIZE = 12;
    /** Con la vista en vivo la foto debe ser casi de este mismo tick: los avisos empiezan al suscribirse. */
    private static final int LIVE_CACHE_TICKS = 2;
    private static final int MAX_TAG_BYTES = 4096;
    private static final Map<ServerPlayer, Long> LAST_REQUEST = new WeakHashMap<>();
    private static final Map<Key, Cached> CACHE = new LinkedHashMap<>();

    private record Key(ResourceKey<Level> dimension, Vec3 anchor, int axis, int facing) {
    }

    private static final class Cached {
        private final long tick;
        private final PortalViewData data;
        private List<PortalViewExtras.BlockGhost> blocks;

        private Cached(long tick, PortalViewData data) {
            this.tick = tick;
            this.data = data;
        }
    }

    private PortalNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        // Opcional: se puede entrar a servidores sin el mod y viceversa. La versión sube con cada cambio de formato
        PayloadRegistrar registrar = event.registrar("4").optional();
        registrar.playToServer(PortalViewRequest.TYPE, PortalViewRequest.CODEC, PortalNetwork::onRequest);
        registrar.playToServer(PortalInteractRequest.TYPE, PortalInteractRequest.CODEC, PortalInteractionServer::onRequest);
        registrar.playToClient(PortalViewData.TYPE, PortalViewData.CODEC,
                (data, context) -> PortalViewClient.receive(data));
        registrar.playToClient(PortalViewStatus.TYPE, PortalViewStatus.CODEC,
                (status, context) -> PortalViewClient.receive(status));
        registrar.playToClient(PortalViewExtras.TYPE, PortalViewExtras.CODEC,
                (extras, context) -> PortalViewClient.receive(extras));
        registrar.playToClient(PortalViewDelta.TYPE, PortalViewDelta.CODEC,
                (delta, context) -> PortalViewClient.receive(delta));
    }

    private static void onRequest(PortalViewRequest request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_SERVER)) {
            return;
        }
        long now = player.server.getTickCount();
        Long last = LAST_REQUEST.get(player);
        if (last != null && now - last < MIN_TICKS_BETWEEN_REQUESTS) {
            return;
        }
        LAST_REQUEST.put(player, now);

        BlockPos pos = request.portal();
        if (!pos.closerToCenterThan(player.position(), MAX_DISTANCE) || !player.serverLevel().isLoaded(pos)) {
            return;
        }
        BlockState state = player.serverLevel().getBlockState(pos);
        if (!PortalDestinations.isPortal(state)) {
            return;
        }
        PortalDestinations.find(player, pos, state).ifPresentOrElse(destination -> {
            if (!destination.exists()) {
                // Todavía no hay nada que mostrar (portal por crear, zona sin explorar): el cliente conserva el portal normal
                PortalDestinations.preload(destination, 3);
                PacketDistributor.sendToPlayer(player, new PortalViewStatus(pos, PortalViewStatus.CLOSED, 0.0F));
                return;
            }
            // Si faltan chunks se piden y el cliente volverá a preguntar
            PortalDestinations.preload(destination, 3);
            if (isReady(destination)) {
                answer(player, pos, request, destination, now);
            }
        }, () -> PacketDistributor.sendToPlayer(player, new PortalViewStatus(pos, PortalViewStatus.CLOSED, 0.0F)));
    }

    private static void answer(ServerPlayer player, BlockPos pos, PortalViewRequest request,
            PortalDestinations.Destination destination, long now) {
        boolean live = TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_LIVE) && (request.flags() & PortalViewRequest.LIVE) != 0;
        if (live) {
            // Antes de armar la foto y en el mismo tick: ningún cambio queda entre la foto y los avisos
            PortalViewTracker.subscribe(player, pos, destination.level().dimension(), destination.anchor(), now);
        }
        Cached cached = cached(destination, now, live);
        PortalViewData data = cached.data;
        if (request.hash() == data.hash()) {
            PacketDistributor.sendToPlayer(player, new PortalViewStatus(pos, PortalViewStatus.UNCHANGED, data.time()));
        } else {
            PacketDistributor.sendToPlayer(player, data.forPortal(pos));
        }
        int flags = TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_EXTRAS)
                ? request.flags() & (PortalViewRequest.ENTITIES | PortalViewRequest.BLOCK_ENTITIES) : 0;
        if (flags == 0) {
            return;
        }
        boolean wantsBlocks = (flags & PortalViewRequest.BLOCK_ENTITIES) != 0;
        List<PortalViewExtras.Ghost> entities = (flags & PortalViewRequest.ENTITIES) != 0
                ? entities(destination.level(), data) : List.of();
        List<PortalViewExtras.BlockGhost> blocks = List.of();
        if (wantsBlocks) {
            if (cached.blocks == null) {
                cached.blocks = blockEntities(destination.level(), data);
            }
            blocks = cached.blocks;
        }
        PacketDistributor.sendToPlayer(player, new PortalViewExtras(pos, data.hash(), wantsBlocks, entities, blocks));
    }

    private static Cached cached(PortalDestinations.Destination destination, long now, boolean live) {
        Key key = new Key(destination.level().dimension(), destination.anchor(),
                destination.axis() == null ? -1 : destination.axis() == Direction.Axis.X ? 0 : 1,
                destination.facing().get2DDataValue());
        Cached cached = CACHE.get(key);
        long age = cached == null ? -1 : now - cached.tick;
        if (cached != null && age >= 0 && age < (live ? LIVE_CACHE_TICKS : CACHE_TICKS)) {
            return cached;
        }
        Iterator<Cached> iterator = CACHE.values().iterator();
        while (CACHE.size() >= CACHE_SIZE && iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
        cached = new Cached(now, snapshot(BlockPos.ZERO, destination));
        CACHE.put(key, cached);
        return cached;
    }

    /** Vacía lo guardado, al cerrar el servidor o cambiar de mundo. */
    public static void clearCache() {
        CACHE.clear();
        LAST_REQUEST.clear();
        PortalViewTracker.clear();
    }

    private static boolean isReady(PortalDestinations.Destination destination) {
        BlockPos min = PortalViewData.minCorner(destination.anchor());
        ChunkPos from = new ChunkPos(min);
        ChunkPos to = new ChunkPos(min.offset(PortalViewData.SIZE_X - 1, 0, PortalViewData.SIZE_Z - 1));
        for (int x = from.x; x <= to.x; x++) {
            for (int z = from.z; z <= to.z; z++) {
                if (destination.level().getChunkSource().getChunkNow(x, z) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static PortalViewData snapshot(BlockPos portal, PortalDestinations.Destination destination) {
        ServerLevel level = destination.level();
        BlockPos min = PortalViewData.minCorner(destination.anchor());
        int[] blocks = new int[PortalViewData.VOLUME];
        byte[] light = new byte[PortalViewData.VOLUME];
        List<Integer> palette = new ArrayList<>();
        Map<Integer, Integer> indices = new HashMap<>();
        boolean sky = level.dimensionType().hasSkyLight();
        // De noche el cielo del destino también es oscuro
        int darken = sky ? level.getSkyDarken() : 0;
        int ambient = ambient(level);
        int cells = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int index = 0;
        for (int y = 0; y < PortalViewData.SIZE_Y; y++) {
            for (int z = 0; z < PortalViewData.SIZE_Z; z++) {
                for (int x = 0; x < PortalViewData.SIZE_X; x++, index++) {
                    pos.setWithOffset(min, x, y, z);
                    int id = Block.getId(level.getBlockState(pos));
                    blocks[index] = indices.computeIfAbsent(id, key -> {
                        palette.add(key);
                        return palette.size() - 1;
                    });
                    light[index] = (byte) cellLight(level, pos, sky, darken, ambient);
                    cells += PortalViewData.cellHash(index, id, light[index]);
                }
            }
        }
        ResourceLocation biome = level.getBiome(BlockPos.containing(destination.anchor())).unwrapKey()
                .orElse(Biomes.PLAINS).location();
        int axis = destination.axis() == null ? -1 : destination.axis() == Direction.Axis.X ? 0 : 1;
        int[] paletteIds = palette.stream().mapToInt(Integer::intValue).toArray();
        // La hora del día no cuenta: cambia siempre y el cliente la recibe aparte
        int hash = PortalViewData.finishHash(cells, axis, destination.facing().get2DDataValue());
        return new PortalViewData(portal, destination.anchor(), axis, destination.facing().get2DDataValue(), biome, sky,
                level.dimensionType().effectsLocation(), (float) level.getTimeOfDay(1.0F), hash,
                paletteIds, blocks, light);
    }

    /** Brillo mínimo: el cliente ilumina con el mapa de luz de SU dimensión. */
    static int ambient(ServerLevel level) {
        return level.dimension() == Level.NETHER ? 9 : level.dimension() == Level.END ? 11 : 4;
    }

    /** Luz combinada de una celda de la foto (la misma para la foto entera y para los cambios sueltos). */
    static int cellLight(ServerLevel level, BlockPos pos, boolean sky, int darken, int ambient) {
        int skyLight = sky ? Math.max(0, level.getBrightness(LightLayer.SKY, pos) - darken) * 9 / 10 : 0;
        return Math.max(ambient, Math.max(skyLight, level.getBrightness(LightLayer.BLOCK, pos)));
    }

    private static AABB box(PortalViewData data) {
        BlockPos min = PortalViewData.minCorner(data.anchor());
        return new AABB(min.getX(), min.getY(), min.getZ(), min.getX() + PortalViewData.SIZE_X,
                min.getY() + PortalViewData.SIZE_Y, min.getZ() + PortalViewData.SIZE_Z);
    }

    private static List<PortalViewExtras.Ghost> entities(ServerLevel level, PortalViewData data) {
        List<Entity> found = level.getEntities((Entity) null, box(data),
                entity -> !(entity instanceof Player) && !entity.isSpectator() && !entity.isRemoved()
                        && !entity.isPassenger() && entity.getType().canSerialize());
        found.sort(Comparator.comparingDouble(entity -> entity.position().distanceToSqr(data.anchor())));
        List<PortalViewExtras.Ghost> result = new ArrayList<>();
        for (Entity entity : found) {
            if (result.size() >= PortalViewExtras.MAX_ENTITIES) {
                break;
            }
            CompoundTag tag = new CompoundTag();
            entity.saveWithoutId(tag);
            // Lo que no cambia cómo se ve la entidad o cuesta mucho de enviar
            for (String key : new String[] {"Passengers", "Brain", "leash", "UUID", "Attributes", "Inventory", "Offers",
                    "Motion", "Pos", "Rotation", "data", "RootVehicle", "Tags", "ForgeData", "NeoForgeData", "neoforge:attachments"}) {
                tag.remove(key);
            }
            if (tag.sizeInBytes() > MAX_TAG_BYTES) {
                continue;
            }
            float head = entity instanceof LivingEntity living ? living.getYHeadRot() : entity.getYRot();
            result.add(new PortalViewExtras.Ghost(entity.getId(), BuiltInRegistries.ENTITY_TYPE.getId(entity.getType()),
                    entity.position(), entity.getYRot(), entity.getXRot(), head, tag));
        }
        return result;
    }

    private static List<PortalViewExtras.BlockGhost> blockEntities(ServerLevel level, PortalViewData data) {
        AABB box = box(data);
        List<BlockEntity> found = new ArrayList<>();
        for (int chunkX = (int) Math.floor(box.minX) >> 4; chunkX <= (int) Math.floor(box.maxX - 1) >> 4; chunkX++) {
            for (int chunkZ = (int) Math.floor(box.minZ) >> 4; chunkZ <= (int) Math.floor(box.maxZ - 1) >> 4; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    BlockPos pos = entity.getBlockPos();
                    // Los que se pintan con el modelo del bloque ya están en la foto
                    if (box.contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                            && entity.getBlockState().getRenderShape() != RenderShape.MODEL) {
                        found.add(entity);
                    }
                }
            }
        }
        found.sort(Comparator.comparingDouble(entity -> entity.getBlockPos().distToCenterSqr(data.anchor())));
        List<PortalViewExtras.BlockGhost> result = new ArrayList<>();
        for (BlockEntity entity : found) {
            if (result.size() >= PortalViewExtras.MAX_BLOCKS) {
                break;
            }
            CompoundTag tag = entity.getUpdateTag(level.registryAccess());
            if (tag.sizeInBytes() <= MAX_TAG_BYTES) {
                result.add(new PortalViewExtras.BlockGhost(entity.getBlockPos(),
                        BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(entity.getType()), tag));
            }
        }
        return result;
    }
}
