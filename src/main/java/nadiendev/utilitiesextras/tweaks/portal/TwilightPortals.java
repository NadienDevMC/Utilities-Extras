package nadiendev.utilitiesextras.tweaks.portal;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Salida de un portal de Twilight Forest sin llamar a su teletransportador (que la construiría): primero
 * su propia caché de portales usados y, si no, un portal ya existente en chunks cargados. Por reflexión.
 */
final class TwilightPortals {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation PORTAL = ResourceLocation.parse("twilightforest:twilight_portal");
    private static final ResourceKey<Level> TWILIGHT =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse("twilightforest:twilight_forest"));
    private static final int SEARCH_CHUNKS = 3;
    private static boolean cacheBroken;

    private TwilightPortals() {
    }

    static boolean matches(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(PORTAL);
    }

    static Optional<PortalDestinations.Destination> find(ServerLevel level, ModdedPortals.Shape source) {
        ServerLevel target = level.getServer().getLevel(level.dimension() == TWILIGHT ? Level.OVERWORLD : TWILIGHT);
        if (target == null) {
            return Optional.empty();
        }
        BlockPos exit = cached(target, source);
        if (exit != null) {
            // Si el chunk ya está cargado se comprueba que el portal siga ahí
            LevelChunk chunk = target.getChunkSource().getChunkNow(exit.getX() >> 4, exit.getZ() >> 4);
            if (chunk == null) {
                return destination(target, Vec3.atBottomCenterOf(exit).add(0, 1, 0), null);
            }
            if (matches(chunk.getBlockState(exit))) {
                return at(target, exit);
            }
        }
        WorldBorder border = target.getWorldBorder();
        double scale = DimensionType.getTeleportationScale(level.dimensionType(), target.dimensionType());
        BlockPos from = source.key();
        BlockPos scaled = border.clampToBounds(from.getX() * scale, from.getY(), from.getZ() * scale);
        BlockPos loaded = search(target, scaled);
        return loaded == null ? Optional.empty() : at(target, loaded);
    }

    private static Optional<PortalDestinations.Destination> at(ServerLevel target, BlockPos exit) {
        return ModdedPortals.shape(target, exit, target::isLoaded)
                .flatMap(shape -> destination(target, shape.base(), shape.axis()));
    }

    private static Optional<PortalDestinations.Destination> destination(ServerLevel target, Vec3 anchor,
            Direction.Axis axis) {
        return Optional.of(new PortalDestinations.Destination(target, anchor, axis, Direction.SOUTH, true));
    }

    /** La caché de Twilight Forest va por dimensión de llegada y columna del portal de origen. */
    private static BlockPos cached(ServerLevel target, ModdedPortals.Shape source) {
        if (cacheBroken) {
            return null;
        }
        try {
            Class<?> type = Class.forName("twilightforest.world.TeleporterCache");
            Object cache = type.getMethod("get", ServerLevel.class).invoke(null, target);
            Method lookup = type.getMethod("getPortalPosition", ResourceLocation.class, ColumnPos.class);
            for (BlockPos pos : source.blocks()) {
                Object found = lookup.invoke(cache, target.dimension().location(), new ColumnPos(pos.getX(), pos.getZ()));
                if (found != null) {
                    Field field = found.getClass().getDeclaredField("pos");
                    field.setAccessible(true);
                    return (BlockPos) field.get(found);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            cacheBroken = true;
            LOGGER.warn("No se pudo leer la caché de portales de Twilight Forest", exception);
        }
        return null;
    }

    /** Portal más cercano a {@code center} sin cargar ningún chunk. */
    private static BlockPos search(ServerLevel level, BlockPos center) {
        BlockPos best = null;
        double distance = Double.MAX_VALUE;
        for (int x = (center.getX() >> 4) - SEARCH_CHUNKS; x <= (center.getX() >> 4) + SEARCH_CHUNKS; x++) {
            for (int z = (center.getZ() >> 4) - SEARCH_CHUNKS; z <= (center.getZ() >> 4) + SEARCH_CHUNKS; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (int index = 0; index < chunk.getSectionsCount(); index++) {
                    LevelChunkSection section = chunk.getSection(index);
                    if (!section.maybeHas(TwilightPortals::matches)) {
                        continue;
                    }
                    int bottom = chunk.getSectionYFromSectionIndex(index) << 4;
                    for (int i = 0; i < 4096; i++) {
                        if (!matches(section.getBlockState(i & 15, i >> 8, (i >> 4) & 15))) {
                            continue;
                        }
                        BlockPos pos = new BlockPos((x << 4) + (i & 15), bottom + (i >> 8), (z << 4) + ((i >> 4) & 15));
                        // Solo cuenta la distancia horizontal: la altura del destino no se conoce
                        double next = pos.distSqr(center.atY(pos.getY()));
                        if (next < distance) {
                            distance = next;
                            best = pos;
                        }
                    }
                }
            }
        }
        return best;
    }
}
