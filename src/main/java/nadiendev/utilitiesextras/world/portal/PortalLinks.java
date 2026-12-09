package nadiendev.utilitiesextras.world.portal;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.StructureTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/** Remembers, per player, which portal each trip started from. */
public final class PortalLinks {

    private static final String NETHER_LINKS = "utilitiesextras:nether_links";
    private static final String END_ENTRY = "utilitiesextras:end_entry";
    private static final int MAX_LINKS = 16;
    private static final int MATCH_DISTANCE = 16;

    private PortalLinks() {
    }

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) {
            root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static boolean sameSpot(CompoundTag link, ResourceKey<Level> from, ResourceKey<Level> to, BlockPos pos) {
        return link.getString("from").equals(from.location().toString())
                && link.getString("to").equals(to.location().toString())
                && BlockPos.of(link.getLong("at")).closerThan(pos, MATCH_DISTANCE);
    }

    /** Portal in {@code target} linked to the portal the player is standing in. */
    public static Optional<BlockPos> findNether(ServerPlayer player, ServerLevel target, BlockPos from) {
        ListTag links = data(player).getList(NETHER_LINKS, Tag.TAG_COMPOUND);
        for (int i = links.size() - 1; i >= 0; i--) {
            CompoundTag link = links.getCompound(i);
            if (sameSpot(link, player.level().dimension(), target.dimension(), from)) {
                BlockPos portal = BlockPos.of(link.getLong("portal"));
                if (target.getBlockState(portal).is(Blocks.NETHER_PORTAL)) {
                    return Optional.of(portal);
                }
            }
        }
        return Optional.empty();
    }

    /** Dimensión desde la que se llegó a este portal del Nether. */
    public static Optional<ResourceKey<Level>> netherOrigin(ServerPlayer player, BlockPos portal) {
        ListTag links = data(player).getList(NETHER_LINKS, Tag.TAG_COMPOUND);
        for (int i = links.size() - 1; i >= 0; i--) {
            CompoundTag link = links.getCompound(i);
            ResourceLocation to = ResourceLocation.tryParse(link.getString("to"));
            if (to != null && link.getString("from").equals(Level.NETHER.location().toString())
                    && BlockPos.of(link.getLong("at")).closerThan(portal, MATCH_DISTANCE)) {
                return Optional.of(ResourceKey.create(Registries.DIMENSION, to));
            }
        }
        return Optional.empty();
    }

    public static void rememberNether(ServerPlayer player, ServerLevel destination, BlockPos arrival, BlockPos origin) {
        CompoundTag data = data(player);
        ListTag links = data.getList(NETHER_LINKS, Tag.TAG_COMPOUND);
        ResourceKey<Level> source = player.level().dimension();
        links.removeIf(tag -> sameSpot((CompoundTag) tag, destination.dimension(), source, arrival));
        CompoundTag link = new CompoundTag();
        link.putString("from", destination.dimension().location().toString());
        link.putString("to", source.location().toString());
        link.putLong("at", arrival.asLong());
        link.putLong("portal", origin.asLong());
        links.add(link);
        while (links.size() > MAX_LINKS) {
            links.remove(0);
        }
        data.put(NETHER_LINKS, links);
    }

    public static void rememberEndEntry(ServerPlayer player, BlockPos portal) {
        CompoundTag entry = new CompoundTag();
        entry.putString("dimension", player.level().dimension().location().toString());
        entry.putLong("portal", portal.asLong());
        data(player).put(END_ENTRY, entry);
    }

    /** Portal por el que el jugador entró al End, si se recuerda. */
    public static Optional<GlobalPos> endEntry(ServerPlayer player) {
        CompoundTag entry = data(player).getCompound(END_ENTRY);
        ResourceLocation id = ResourceLocation.tryParse(entry.getString("dimension"));
        return entry.isEmpty() || id == null ? Optional.empty() : Optional.of(GlobalPos.of(
                ResourceKey.create(Registries.DIMENSION, id), BlockPos.of(entry.getLong("portal"))));
    }

    public static Optional<DimensionTransition> findEndReturn(ServerPlayer player) {
        CompoundTag entry = data(player).getCompound(END_ENTRY);
        ResourceLocation id = ResourceLocation.tryParse(entry.getString("dimension"));
        if (entry.isEmpty() || id == null) {
            return Optional.empty();
        }
        ServerLevel level = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (level == null) {
            return Optional.empty();
        }
        return findSafeSpot(level, BlockPos.of(entry.getLong("portal")))
                .map(spot -> new DimensionTransition(level, Vec3.atBottomCenterOf(spot), Vec3.ZERO,
                        player.getYRot(), player.getXRot(),
                        DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET)));
    }

    /**
     * A dónde sale del End: junto al portal por el que entró; si no se recuerda (o ya no hay sitio),
     * junto al portal de la fortaleza, que queda recordado.
     */
    public static Optional<DimensionTransition> endReturnOrStronghold(ServerPlayer player) {
        Optional<DimensionTransition> back = findEndReturn(player);
        if (back.isPresent()) {
            return back;
        }
        ServerLevel overworld = player.server.overworld();
        Optional<BlockPos> portal = findStrongholdPortal(overworld);
        if (portal.isEmpty()) {
            return Optional.empty();
        }
        CompoundTag entry = new CompoundTag();
        entry.putString("dimension", overworld.dimension().location().toString());
        entry.putLong("portal", portal.get().asLong());
        data(player).put(END_ENTRY, entry);
        return findEndReturn(player);
    }

    /** Un marco del portal de la fortaleza más cercana al origen. Genera sus chunks si hace falta. */
    private static Optional<BlockPos> findStrongholdPortal(ServerLevel level) {
        BlockPos located = level.findNearestMapStructure(StructureTags.EYE_OF_ENDER_LOCATED, BlockPos.ZERO, 100, false);
        if (located == null) {
            return Optional.empty();
        }
        ChunkPos chunk = new ChunkPos(located);
        level.getChunk(chunk.x, chunk.z);
        for (StructureStart start : level.structureManager().startsForStructure(chunk, structure -> true)) {
            for (StructurePiece piece : start.getPieces()) {
                if (!(piece instanceof StrongholdPieces.PortalRoom)) {
                    continue;
                }
                BoundingBox box = piece.getBoundingBox();
                for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(),
                        box.maxX(), box.maxY(), box.maxZ())) {
                    if (level.getBlockState(pos).is(Blocks.END_PORTAL_FRAME)) {
                        return Optional.of(pos.immutable());
                    }
                }
            }
        }
        return Optional.empty();
    }

    /** Closest spot beside the portal with solid ground and room for a player. */
    private static Optional<BlockPos> findSafeSpot(ServerLevel level, BlockPos portal) {
        int[] heights = {0, 1, -1, 2, -2, 3, -3, 4};
        for (int radius = 1; radius <= 6; radius++) {
            for (int dy : heights) {
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                            continue;
                        }
                        BlockPos spot = portal.offset(dx, dy, dz);
                        if (level.getBlockState(spot.below()).isFaceSturdy(level, spot.below(), Direction.UP)
                                && isFree(level, spot) && isFree(level, spot.above())) {
                            return Optional.of(spot);
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getFluidState(pos).isEmpty()
                && !level.getBlockState(pos).is(Blocks.END_PORTAL)
                && !level.getBlockState(pos).is(Blocks.FIRE);
    }
}
