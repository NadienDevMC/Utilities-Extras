package nadiendev.utilitiesextras.map.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftbchunks.client.FTBChunksClient;
import dev.ftb.mods.ftbchunks.client.map.MapRegion;
import nadiendev.utilitiesextras.map.CaveMode;
import nadiendev.utilitiesextras.map.MapClientConfig;
import nadiendev.utilitiesextras.map.MapServerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cave layers kept in memory as region textures that replace the surface textures of FTB Chunks while
 * the player is underground. The saved FTB map is never touched. All of it runs on the render thread.
 */
public final class CaveMap {

    private static final int REGION_SIZE = 512;
    private static final int MAX_TILES = 48;
    private static final int SOLID = 0x0A0A0A;
    private static final int PIT = 0x18101C;

    private record Key(int layer, int x, int z) {
    }

    private static final class Tile {
        final NativeImage image = new NativeImage(NativeImage.Format.RGBA, REGION_SIZE, REGION_SIZE, false);
        final int texture = TextureUtil.generateTextureId();
        boolean dirty = true;

        Tile() {
            image.fillRect(0, 0, REGION_SIZE, REGION_SIZE, 0xFF000000);
            TextureUtil.prepareImage(texture, REGION_SIZE, REGION_SIZE);
        }

        void upload() {
            if (dirty) {
                RenderSystem.bindTexture(texture);
                image.upload(0, 0, 0, false);
                dirty = false;
            }
        }

        void close() {
            TextureUtil.releaseTextureId(texture);
            image.close();
        }
    }

    private static final Map<Key, Tile> TILES = new LinkedHashMap<>(16, 0.75F, true);
    private static final List<ChunkPos> OFFSETS = new ArrayList<>();
    private static Tile blank;
    private static ResourceKey<Level> dimension;
    private static boolean active;
    private static boolean underground;
    private static int layer;
    private static int layerHeight = 8;
    private static int offset;
    private static int cursor;
    private static int offsetsRadius = -1;
    private static boolean changed;
    private static int ticks;

    private CaveMap() {
    }

    public static boolean isActive() {
        return active;
    }

    private static boolean replaces(MapRegion region) {
        return active && region.dimension.dimension.equals(dimension);
    }

    /** Image of the region in the shown layer, or {@code null} to keep the surface one. */
    public static NativeImage image(MapRegion region) {
        return replaces(region) ? tile(region).image : null;
    }

    /** Texture of the region in the shown layer, or -1 to keep the surface one. */
    public static int texture(MapRegion region) {
        if (!replaces(region)) {
            return -1;
        }
        Tile tile = tile(region);
        tile.upload();
        return tile.texture;
    }

    private static Tile tile(MapRegion region) {
        Tile tile = TILES.get(new Key(layer, region.pos.x(), region.pos.z()));
        if (tile != null) {
            return tile;
        }
        if (blank == null) {
            blank = new Tile();
        }
        return blank;
    }

    /** Whether something at this height belongs to the shown layer. */
    public static boolean inLayer(double y) {
        int base = layer * layerHeight;
        return y >= base - layerHeight - 1 && y <= base + layerHeight + 2;
    }

    public static int currentLayerY() {
        return layer * layerHeight;
    }

    public static void shiftLayer(int amount) {
        offset += amount;
    }

    public static void resetOffset() {
        offset = 0;
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null) {
            clear();
            return;
        }
        if (!level.dimension().equals(dimension)) {
            clear();
            dimension = level.dimension();
        }
        CaveMode mode = MapClientConfig.CAVE_MODE.get();
        underground = isUnderground(level, player);
        boolean nowActive = mode != CaveMode.OFF && MapServerConfig.caveMapAllowed()
                && (mode == CaveMode.ALWAYS || underground || offset != 0);
        int height = MapClientConfig.LAYER_HEIGHT.get();
        if (height != layerHeight) {
            releaseTiles();
            layerHeight = height;
        }
        int nowLayer = Mth.clamp(Math.floorDiv(player.getBlockY(), height) + offset,
                Math.floorDiv(level.getMinBuildHeight(), height),
                Math.floorDiv(level.getMaxBuildHeight() - 1, height));
        if (nowActive != active || nowLayer != layer) {
            active = nowActive;
            layer = nowLayer;
            cursor = 0;
            FTBChunksClient.INSTANCE.scheduleMinimapUpdate();
        }
        if (!active) {
            return;
        }
        scan(level, player);
        if (++ticks % 10 == 0 && changed) {
            changed = false;
            TILES.values().forEach(Tile::upload);
            FTBChunksClient.INSTANCE.scheduleMinimapUpdate();
        }
    }

    private static boolean isUnderground(ClientLevel level, LocalPlayer player) {
        if (level.dimensionType().hasCeiling()) {
            return true;
        }
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        int sky = level.getBrightness(LightLayer.SKY, eye);
        // Two thresholds so the map does not flicker at cave mouths
        boolean covered = eye.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING, eye.getX(), eye.getZ()) - 4;
        return covered && sky <= (underground ? 7 : 2);
    }

    private static void scan(ClientLevel level, LocalPlayer player) {
        int radius = MapClientConfig.SCAN_RADIUS.get();
        if (radius != offsetsRadius) {
            offsetsRadius = radius;
            OFFSETS.clear();
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    OFFSETS.add(new ChunkPos(x, z));
                }
            }
            OFFSETS.sort(Comparator.comparingInt(pos -> pos.x * pos.x + pos.z * pos.z));
            cursor = 0;
        }
        ChunkPos center = player.chunkPosition();
        for (int i = MapClientConfig.CHUNKS_PER_TICK.get(); i > 0; i--) {
            ChunkPos around = OFFSETS.get(cursor++ % OFFSETS.size());
            if (level.getChunkSource().getChunk(center.x + around.x, center.z + around.z, ChunkStatus.FULL, false)
                    instanceof LevelChunk chunk) {
                scanChunk(level, chunk);
            }
        }
        cursor %= OFFSETS.size();
    }

    private static void scanChunk(ClientLevel level, LevelChunk chunk) {
        ChunkPos pos = chunk.getPos();
        Tile tile = TILES.computeIfAbsent(new Key(layer, pos.x >> 5, pos.z >> 5), key -> new Tile());
        trim();
        int base = layer * layerHeight;
        int top = Math.min(base + layerHeight + 1, level.getMaxBuildHeight() - 1);
        int bottom = Math.max(base - layerHeight, level.getMinBuildHeight());
        boolean light = MapClientConfig.LIGHT_SHADING.get();
        BlockPos.MutableBlockPos block = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int color = columnColor(level, chunk, block.set(pos.getMinBlockX() + x, top, pos.getMinBlockZ() + z), top, bottom, light);
                int pixelX = (pos.getMinBlockX() + x) & (REGION_SIZE - 1);
                int pixelZ = (pos.getMinBlockZ() + z) & (REGION_SIZE - 1);
                // NativeImage stores ABGR
                int abgr = 0xFF000000 | (color & 0xFF) << 16 | color & 0xFF00 | color >> 16 & 0xFF;
                if (tile.image.getPixelRGBA(pixelX, pixelZ) != abgr) {
                    tile.image.setPixelRGBA(pixelX, pixelZ, abgr);
                    tile.dirty = true;
                    changed = true;
                }
            }
        }
    }

    /** First floor under open space inside the layer. */
    private static int columnColor(ClientLevel level, LevelChunk chunk, BlockPos.MutableBlockPos pos, int top, int bottom, boolean light) {
        boolean open = false;
        for (int y = top; y >= bottom; y--) {
            BlockState state = chunk.getBlockState(pos.setY(y));
            if (state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty()) {
                open = true;
            } else if (open) {
                int rgb = state.getMapColor(level, pos).col;
                if (rgb == 0) {
                    rgb = 0x808080;
                }
                float shade = 0.45F + 0.55F * (y - bottom) / Math.max(1, top - bottom);
                if (light) {
                    shade += 0.35F * level.getBrightness(LightLayer.BLOCK, pos.setY(y + 1)) / 15F;
                }
                return scale(rgb >> 16 & 0xFF, shade) << 16 | scale(rgb >> 8 & 0xFF, shade) << 8 | scale(rgb & 0xFF, shade);
            }
        }
        return open ? PIT : SOLID;
    }

    private static int scale(int channel, float shade) {
        return Math.min(255, (int) (channel * shade));
    }

    private static void trim() {
        Iterator<Tile> oldest = TILES.values().iterator();
        while (TILES.size() > MAX_TILES && oldest.hasNext()) {
            oldest.next().close();
            oldest.remove();
        }
    }

    private static void releaseTiles() {
        TILES.values().forEach(Tile::close);
        TILES.clear();
    }

    public static void clear() {
        releaseTiles();
        dimension = null;
        active = false;
        underground = false;
        offset = 0;
        cursor = 0;
    }
}
