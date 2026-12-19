package nadiendev.utilitiesextras.tweaks;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import nadiendev.utilitiesextras.command.ModCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * /rtp sin bloquear el hilo del servidor: se pone un ticket en el chunk candidato y se consulta cada tick
 * hasta que los hilos de generación lo dejan listo. Nunca se pide el chunk de forma síncrona.
 */
public final class RandomTeleport {

    private static final TicketType<ChunkPos> TICKET =
            TicketType.create("utilitiesextras_rtp", Comparator.comparingLong(ChunkPos::toLong));
    private static final int TIMEOUT_TICKS = 600;
    private static final int PICKS_PER_ATTEMPT = 64;
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Map<UUID, Search> SEARCHES = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    private static final class Search {
        private final ResourceKey<Level> dimension;
        @Nullable
        private ChunkPos chunk;
        private int x;
        private int z;
        private int attempts;
        private int waited;
        private int outsideBorder;
        private int ocean;
        private int claimed;
        private int timeouts;
        private int unsafe;

        private Search(ResourceKey<Level> dimension) {
            this.dimension = dimension;
        }
    }

    private RandomTeleport() {
    }

    static void register(IEventBus bus) {
        bus.addListener(RandomTeleport::onRegisterCommands);
        bus.addListener(RandomTeleport::onServerTick);
        bus.addListener(RandomTeleport::onServerStopped);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(command());
        ModCommands.register(event.getDispatcher(), RandomTeleport::command);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("rtp")
                .requires(source -> TweaksConfig.isOn(TweaksConfig.RTP))
                .executes(RandomTeleport::start);
    }

    private static int start(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        CommandSourceStack source = context.getSource();
        ResourceKey<Level> dimension = player.level().dimension();
        if (TweaksConfig.RTP_BLOCKED_DIMENSIONS.get().contains(dimension.location().toString())) {
            source.sendFailure(Component.translatable("utilitiesextras.rtp.blocked_dimension"));
            return 0;
        }
        if (SEARCHES.containsKey(player.getUUID())) {
            source.sendFailure(Component.translatable("utilitiesextras.rtp.already_searching"));
            return 0;
        }
        long now = System.currentTimeMillis();
        long until = COOLDOWNS.getOrDefault(player.getUUID(), 0L);
        if (until > now && !source.hasPermission(2)) {
            source.sendFailure(Component.translatable("utilitiesextras.rtp.cooldown", (until - now + 999) / 1000));
            return 0;
        }
        SEARCHES.put(player.getUUID(), new Search(dimension));
        source.sendSuccess(() -> Component.translatable("utilitiesextras.rtp.searching"), false);
        return 1;
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (SEARCHES.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, Search>> iterator = SEARCHES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Search> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            Search search = entry.getValue();
            ServerLevel level = server.getLevel(search.dimension);
            if (player == null || level == null || !player.isAlive() || player.level() != level) {
                release(level, search);
                iterator.remove();
            } else if (advance(player, level, search)) {
                release(level, search);
                iterator.remove();
            }
        }
    }

    /** Devuelve true cuando la búsqueda terminó, con éxito o sin él. */
    private static boolean advance(ServerPlayer player, ServerLevel level, Search search) {
        if (search.chunk == null) {
            if (search.attempts >= TweaksConfig.RTP_ATTEMPTS.get()) {
                WorldBorder border = level.getWorldBorder();
                LOGGER.warn("/rtp found nothing for {} in {}: attempts={}, chunk timeouts={}, unsafe chunks={}, "
                                + "outside border={}, ocean={}, claimed={}, border size={}, center={},{}",
                        player.getScoreboardName(), search.dimension.location(), search.attempts, search.timeouts, search.unsafe,
                        search.outsideBorder, search.ocean, search.claimed, border.getSize(), border.getCenterX(), border.getCenterZ());
                player.sendSystemMessage(Component.translatable("utilitiesextras.rtp.failed"));
                return true;
            }
            search.attempts++;
            pickCandidate(level, search);
            return false;
        }
        LevelChunk chunk = level.getChunkSource().getChunkNow(search.chunk.x, search.chunk.z);
        if (chunk == null) {
            if (++search.waited > TIMEOUT_TICKS) {
                search.timeouts++;
                release(level, search);
            }
            return false;
        }
        BlockPos target = findSafePos(level, chunk, search.x, search.z);
        if (target == null) {
            search.unsafe++;
            release(level, search);
            return false;
        }
        player.stopRiding();
        player.teleportTo(level, target.getX() + 0.5, target.getY(), target.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.resetFallDistance();
        COOLDOWNS.put(player.getUUID(), System.currentTimeMillis() + TweaksConfig.RTP_COOLDOWN.get() * 1000L);
        player.sendSystemMessage(Component.translatable("utilitiesextras.rtp.success",
                target.getX(), target.getY(), target.getZ()));
        return true;
    }

    /**
     * Filtros baratos (borde, océano, claims) antes de pedir el chunk. Los descartes no gastan intentos:
     * se prueban varios puntos y solo cuenta el chunk que de verdad se carga.
     */
    private static void pickCandidate(ServerLevel level, Search search) {
        WorldBorder border = level.getWorldBorder();
        // El radio se recorta al borde del mundo: con un borde menor que la config no habría ningún punto válido.
        int max = (int) Math.max(1, Math.min(TweaksConfig.RTP_MAX_RADIUS.get(), border.getSize() / 2 - 16));
        int min = Math.min(TweaksConfig.RTP_MIN_RADIUS.get(), max / 2);
        boolean claims = TweaksConfig.RTP_AVOID_CLAIMS.get() && ModList.get().isLoaded("ftbchunks");
        for (int i = 0; i < PICKS_PER_ATTEMPT; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2;
            double radius = Math.sqrt(min * (double) min + level.random.nextDouble() * (max * (double) max - min * (double) min));
            int x = (int) Math.floor(border.getCenterX() + Math.cos(angle) * radius);
            int z = (int) Math.floor(border.getCenterZ() + Math.sin(angle) * radius);
            BlockPos surface = new BlockPos(x, level.getSeaLevel(), z);
            if (!border.isWithinBounds(surface)) {
                search.outsideBorder++;
                continue;
            }
            // En el último punto se acepta el océano: puede haber islas y es mejor que no cargar nada.
            if (i < PICKS_PER_ATTEMPT - 1
                    && level.getUncachedNoiseBiome(x >> 2, surface.getY() >> 2, z >> 2).is(BiomeTags.IS_OCEAN)) {
                search.ocean++;
                continue;
            }
            ChunkPos chunk = new ChunkPos(surface);
            if (claims && FtbClaims.isClaimed(level.dimension(), chunk)) {
                search.claimed++;
                continue;
            }
            search.x = x;
            search.z = z;
            search.chunk = chunk;
            search.waited = 0;
            level.getChunkSource().addRegionTicket(TICKET, chunk, 0, chunk);
            return;
        }
    }

    private static void release(@Nullable ServerLevel level, Search search) {
        if (level != null && search.chunk != null) {
            level.getChunkSource().removeRegionTicket(TICKET, search.chunk, 0, search.chunk);
        }
        search.chunk = null;
    }

    /** Revisa todo el chunk ya cargado, empezando por la columna elegida, en vez de descartarlo por un solo bloque. */
    @Nullable
    private static BlockPos findSafePos(ServerLevel level, LevelChunk chunk, int x, int z) {
        ChunkPos chunkPos = chunk.getPos();
        WorldBorder border = level.getWorldBorder();
        for (int i = 0; i < 256; i++) {
            int localX = ((x & 15) + i) & 15;
            int localZ = ((z & 15) + i / 16) & 15;
            BlockPos pos = findSafeColumn(level, chunk, chunkPos.getMinBlockX() + localX, chunkPos.getMinBlockZ() + localZ);
            if (pos != null && border.isWithinBounds(pos)) {
                return pos;
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos findSafeColumn(ServerLevel level, LevelChunk chunk, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        if (level.dimensionType().hasCeiling()) {
            int top = level.getMinBuildHeight() + level.getLogicalHeight() - 3;
            for (int y = top; y > level.getMinBuildHeight(); y--) {
                if (isSafe(level, chunk, pos.set(x, y, z))) {
                    return pos.immutable();
                }
            }
            return null;
        }
        pos.set(x, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15) + 1, z);
        return pos.getY() > level.getMinBuildHeight() + 1 && isSafe(level, chunk, pos) ? pos.immutable() : null;
    }

    private static boolean isSafe(ServerLevel level, LevelChunk chunk, BlockPos feet) {
        BlockPos below = feet.below();
        BlockState ground = chunk.getBlockState(below);
        if (ground.getCollisionShape(level, below).isEmpty() || !ground.getFluidState().isEmpty()
                || ground.is(Blocks.MAGMA_BLOCK) || ground.is(Blocks.CACTUS)
                || ground.is(Blocks.CAMPFIRE) || ground.is(Blocks.SOUL_CAMPFIRE)) {
            return false;
        }
        return isFree(level, chunk, feet) && isFree(level, chunk, feet.above());
    }

    private static boolean isFree(ServerLevel level, LevelChunk chunk, BlockPos pos) {
        BlockState state = chunk.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty()
                && !state.is(Blocks.FIRE) && !state.is(Blocks.SOUL_FIRE) && !state.is(Blocks.POWDER_SNOW);
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        SEARCHES.clear();
        COOLDOWNS.clear();
    }
}
