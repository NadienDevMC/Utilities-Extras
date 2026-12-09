package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import nadiendev.utilitiesextras.tweaks.client.PortalViewClient;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class PortalNetwork {

    private static final double MAX_DISTANCE = 64.0;
    private static final int MIN_TICKS_BETWEEN_REQUESTS = 8;
    private static final Map<ServerPlayer, Long> LAST_REQUEST = new WeakHashMap<>();

    private PortalNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        // Opcional: se puede entrar a servidores sin el mod y viceversa
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToServer(PortalViewRequest.TYPE, PortalViewRequest.CODEC, PortalNetwork::onRequest);
        registrar.playToClient(PortalViewData.TYPE, PortalViewData.CODEC,
                (data, context) -> PortalViewClient.receive(data));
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
        PortalDestinations.find(player, pos, state).filter(PortalDestinations.Destination::exists).ifPresent(destination -> {
            // Si faltan chunks se piden y el cliente volverá a preguntar
            PortalDestinations.preload(destination, 3);
            if (isReady(destination)) {
                PacketDistributor.sendToPlayer(player, snapshot(pos, destination));
            }
        });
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
        // Brillo mínimo: el cliente ilumina con el mapa de luz de SU dimensión
        int ambient = level.dimension() == Level.NETHER ? 9 : level.dimension() == Level.END ? 11 : 4;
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
                    int skyLight = sky ? level.getBrightness(LightLayer.SKY, pos) * 9 / 10 : 0;
                    light[index] = (byte) Math.max(ambient, Math.max(skyLight, level.getBrightness(LightLayer.BLOCK, pos)));
                }
            }
        }
        ResourceLocation biome = level.getBiome(BlockPos.containing(destination.anchor())).unwrapKey()
                .orElse(Biomes.PLAINS).location();
        int axis = destination.axis() == null ? -1 : destination.axis() == Direction.Axis.X ? 0 : 1;
        return new PortalViewData(portal, destination.anchor(), axis, destination.facing().get2DDataValue(), biome, sky,
                palette.stream().mapToInt(Integer::intValue).toArray(), blocks, light);
    }
}
